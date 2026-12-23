import {spawn,spawnSync} from "node:child_process";
import {existsSync,readdirSync,watch,mkdirSync,writeFileSync,readFileSync,unlinkSync} from "node:fs";
import {dirname,resolve,join} from "node:path";
import {fileURLToPath} from "node:url";
const root=resolve(dirname(fileURLToPath(import.meta.url)),"..");
const win=process.platform==="win32";
const children=new Set();
const statePath=join(root,".dev/process.json");
let healthTimer;
let stopping=false,restarting=false,dirty=false,timer;
function executable(name){const r=spawnSync(win?"where":"which",[name],{encoding:"utf8"});return r.status===0?r.stdout.trim().split(/\r?\n/)[0]:null;}
function javaVersion(path){
 if(!path)return 0;
 const result=spawnSync(path,["-version"],{encoding:"utf8",windowsHide:true});
 const match=(result.stderr??"").match(/version "(?:1\.)?(\d+)/);
 return match?Number(match[1]):0;
}
let java=process.env.JAVA_HOME?join(process.env.JAVA_HOME,"bin",win?"java.exe":"java"):executable("java");
if(javaVersion(java)<17&&win){
 const base=join(process.env.ProgramFiles??"C:/Program Files","Java");
 if(existsSync(base))java=readdirSync(base).map(n=>join(base,n,"bin","java.exe")).filter(p=>javaVersion(p)>=17).sort((a,b)=>javaVersion(b)-javaVersion(a))[0];
}
if(javaVersion(java)<17)throw new Error("需要 JDK 17 或以上；请设置 JAVA_HOME。");
let launcher=process.env.SBT_LAUNCH_JAR;
if(!launcher&&win){
 const base=join(process.env.APPDATA??"","JetBrains");
 if(existsSync(base))for(const entry of readdirSync(base).sort().reverse()){
  const candidate=join(base,entry,"plugins","Scala","launcher","sbt-launch.jar");
  if(existsSync(candidate)){launcher=candidate;break;}
 }
}
const sbt=executable("sbt");
const vite=join(root,"frontend/node_modules/vite/bin/vite.js");
if(!existsSync(vite))throw new Error("请先执行 npm --prefix frontend ci");
if(!sbt&&!(java&&launcher&&existsSync(launcher)))throw new Error("需要安装 JDK 和 sbt，或设置 JAVA_HOME / SBT_LAUNCH_JAR");
async function freePort(port){
 const {createServer}=await import("node:net");
 await new Promise((ok,no)=>{const s=createServer();s.once("error",()=>no(new Error("端口 "+port+" 已占用，请先停止旧服务；脚本不会杀死其他进程")));s.listen(port,"127.0.0.1",()=>s.close(ok));});
}
function start(label,command,args,cwd,env={}){
 const p=spawn(command,args,{cwd,env:{...process.env,...env},windowsHide:true,stdio:["ignore","pipe","pipe"],shell:win&&/\.cmd$|\.bat$/i.test(command)});
 children.add(p);
 for(const stream of [p.stdout,p.stderr])stream.on("data",data=>process.stdout.write("["+label+"] "+data));
 p.on("error",e=>{console.error("["+label+"]",e.message);children.delete(p);void shutdown();});
 p.on("exit",code=>{children.delete(p);if(!stopping)console.log("["+label+"] 已退出，状态 "+code);});
 return p;
}
async function stop(p){
 if(!p||p.exitCode!==null)return;
 await new Promise(resolve=>{
  p.once("exit",resolve);
  if(win){const killer=spawn("taskkill",["/PID",String(p.pid),"/T","/F"],{windowsHide:true,stdio:"ignore"});killer.on("error",()=>{p.kill();});}
  else p.kill("SIGTERM");
 });
}
let backend;
function startBackend(){
 const env={BIO_PORT:"8001",BIO_SERVE_FRONTEND:"false",BIO_PROJECT_ROOT:root,JAVA_HOME:dirname(dirname(java))};
 backend=launcher?start("backend",java,["-Dsbt.server.autostart=false","-Dbio.dev.root="+root,"-jar",launcher,"run"],join(root,"backend"),env):start("backend",sbt,["run"],join(root,"backend"),env);
}
async function restart(){
 if(stopping)return;
 if(restarting){dirty=true;return;}
 restarting=true;
 console.log("[dev] 后端源码变化，正在停止旧实例并重新编译启动…");
 await stop(backend);
 if(!stopping)startBackend();
 restarting=false;
 if(dirty){dirty=false;await restart();}
}
const watchers=[];
async function shutdown(){
 if(stopping)return;
 stopping=true;clearTimeout(timer);watchers.forEach(w=>w.close());clearInterval(healthTimer);
 await Promise.all([...children].map(stop));
 try {if(JSON.parse(readFileSync(statePath,"utf8")).pid===process.pid)unlinkSync(statePath);}catch{}
 process.exit(0);
}
await freePort(8000);await freePort(8001);await freePort(8002);
mkdirSync(join(root,".dev"),{recursive:true});
writeFileSync(statePath,JSON.stringify({root,pid:process.pid,startedAt:Date.now()-process.uptime()*1000}));
for(const signal of ["SIGINT","SIGTERM"])process.on(signal,()=>void shutdown());
process.on("uncaughtException",e=>{console.error(e);void shutdown();});
process.on("unhandledRejection",e=>{console.error(e);void shutdown();});
startBackend();
const front=start("frontend",process.execPath,[vite,"--host","127.0.0.1","--port","8000","--strictPort"],join(root,"frontend/teacher"),{BIO_API_TARGET:"http://127.0.0.1:8001"});
const student=start("student",process.execPath,[vite,"--host","127.0.0.1","--port","8002","--strictPort"],join(root,"frontend/student"));
student.on("exit",()=>{if(!stopping)void shutdown();});
front.on("exit",()=>{if(!stopping)void shutdown();});
for(const target of ["backend/src","backend/build.sbt","backend/project/build.properties"]){
 watchers.push(watch(join(root,target),{recursive:target.endsWith("/src")},()=>{clearTimeout(timer);timer=setTimeout(()=>void restart(),800);}));
}
let wasReady=false;
healthTimer=setInterval(async()=>{
 try{
  const response=await fetch("http://127.0.0.1:8001/health",{signal:AbortSignal.timeout(2000)});
  const ready=response.ok;
  if(ready&&!wasReady)console.log("[dev] 前后端已就绪：教师 http://localhost:8000/teacher/login | 学生 http://localhost:8002/student/login");
  wasReady=ready;
 }catch{wasReady=false;}
},2500);
console.log("[dev] 前端热更新；后端源码保存后重新编译启动。Ctrl+C 停止本脚本启动的全部进程。");

