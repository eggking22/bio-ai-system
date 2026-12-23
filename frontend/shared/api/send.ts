import {appBase} from "../utils/appBase";
import {deriveApiName} from "./deriveApiName";
export async function send<T>(messageName:string, payload:unknown, signal?:AbortSignal):Promise<T>{
 const response=await fetch("/api/"+deriveApiName(messageName),{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload),signal});
 if(response.status===401){location.replace(appBase+"login");throw new Error("登录已过期");}
 const raw=await response.text();
 let result;
 try { result=JSON.parse(raw); } catch {
  throw new Error(response.status>=500?"后端尚未就绪或正在重启，请稍后重试":"接口未返回有效 JSON，请检查服务地址");
 }
 if(!response.ok) throw new Error(result.error??"请求失败");
 return result as T;
}
