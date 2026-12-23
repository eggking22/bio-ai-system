import {appBase} from "../../utils/appBase";
import {useEffect,useState} from "react";
import {auth,type LoginProfile} from "../../api/auth";
export default function Navigation(){
 const [profile,setProfile]=useState<LoginProfile|null>(null);
 useEffect(()=>{auth<LoginProfile>("me").then(setProfile).catch(()=>{});},[]);
 const links=[[appBase+"graph","知识节点"],[appBase+"question-bank","题库管理"],[appBase+"textbook-search","教材关键词检索"]];
 return <header className="relative z-10 flex h-16 items-center gap-6 border-b border-slate-200 bg-white px-6 shadow-sm">
 <a href={appBase+"graph"} className="flex items-center gap-3 font-semibold"><span className="grid h-9 w-9 place-items-center rounded-xl bg-blue-600 text-white">生</span>生物竞赛 AI 教辅</a>
 <nav className="flex gap-4">{links.map(([href,label])=><a key={href} href={href} aria-current={location.pathname===href?"page":undefined} className={"rounded-lg px-3 py-2 text-sm "+(location.pathname===href?"bg-blue-50 text-blue-600":"text-slate-500 hover:text-blue-600")}>{label}</a>)}</nav>
 <div className="ml-auto flex items-center gap-3 text-sm text-slate-500"><span>{profile?.username} · {profile?.role==="teacher"?"教师":"学生"}</span><button className="text-blue-600" onClick={async()=>{try{await auth("logout");location.replace(appBase+"login");}catch{alert("退出失败，请重试");}}}>退出登录</button></div>
 </header>;
}

