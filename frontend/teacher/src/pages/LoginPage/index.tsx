import {roleUrl} from "../../../../shared/utils/roleUrl";
import type {LoginProfile} from "../../../../shared/api/auth";
import {useState} from "react";
import {auth} from "../../apis/accounts/auth";
export default function LoginPage(){
 const [username,setUsername]=useState(""),[password,setPassword]=useState(""),[error,setError]=useState(""),[busy,setBusy]=useState(false);
 return <main className="grid min-h-screen place-items-center bg-[#f4f6fb] px-5 text-slate-800"><section className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
 <div className="mb-6 grid h-12 w-12 place-items-center rounded-xl bg-blue-600 text-xl font-bold text-white">生</div>
 <h1 className="text-2xl font-semibold">登录生物竞赛 AI 教辅 · 教师端</h1><p className="mb-7 mt-3 text-sm text-slate-500">学生与教师使用各自账号登录</p>
 <form onSubmit={async e=>{e.preventDefault();setBusy(true);setError("");try{const profile=await auth<LoginProfile>("login",{username,password});location.replace(roleUrl(profile.role));}catch(e){setError((e as Error).message);}finally{setBusy(false);}}} className="space-y-5">
 <label className="block text-sm">用户名<input required autoComplete="username" maxLength={100} value={username} onChange={e=>setUsername(e.target.value)} className="mt-2 block w-full rounded-lg border border-slate-200 px-3 py-3 outline-blue-500"/></label>
 <label className="block text-sm">密码<input required type="password" autoComplete="current-password" maxLength={1024} value={password} onChange={e=>setPassword(e.target.value)} className="mt-2 block w-full rounded-lg border border-slate-200 px-3 py-3 outline-blue-500"/></label>
 {error&&<p role="alert" className="text-sm text-red-600">{error}</p>}
 <button disabled={busy} className="w-full rounded-lg bg-blue-600 py-3 font-medium text-white hover:bg-blue-700 disabled:opacity-50">{busy?"正在登录…":"登录"}</button>
 </form><p className="mt-6 text-center text-sm text-slate-600">需要学生登录？ <a className="font-medium text-blue-700 hover:underline" href={roleUrl("student","login")}>切换到学生登录</a></p></section></main>;
}

