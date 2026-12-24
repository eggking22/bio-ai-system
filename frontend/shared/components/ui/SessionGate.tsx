import {appBase} from "../../utils/appBase";
import {useEffect,useState,type ReactNode} from "react";
import {auth,type LoginProfile} from "../../api/auth";
import {roleUrl} from "../../utils/roleUrl";
export default function SessionGate({children}:{children:ReactNode}){
 const [profile,setProfile]=useState<LoginProfile|null>(null),[error,setError]=useState("");
 useEffect(()=>{auth<LoginProfile>("me").then(p=>{
  if(appBase!==`/${p.role}/`){
   const page=location.pathname.slice(appBase.length);
   location.replace(roleUrl(p.role,["exams","graph","question-bank","textbook-search"].includes(page)?page:"graph"));
   return;
  }
  setProfile(p);
 }).catch(e=>{if(e.message==="请先登录")location.replace(appBase+"login");else setError(e.message);});},[]);
 if(!profile)return <div className="grid min-h-screen place-items-center bg-slate-50 text-slate-500">{error?<div role="alert">{error}<button className="ml-4 text-blue-600" onClick={()=>location.reload()}>重试</button></div>:"正在检查登录状态…"}</div>;
 return <>{children}</>;
}

