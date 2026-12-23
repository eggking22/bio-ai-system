export interface LoginProfile {id:number;username:string;role:"student"|"teacher"}
export async function auth<T>(action:"login"|"me"|"logout",body:unknown={}):Promise<T>{
 const response=await fetch("/api/"+action,{method:"POST",credentials:"same-origin",headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
 const data=await response.json().catch(()=>({error:"后端尚未就绪，请稍后重试"}));
 if(!response.ok)throw new Error(data.error??"请求失败");
 return data;
}

