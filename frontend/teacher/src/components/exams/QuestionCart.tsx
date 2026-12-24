import {createContext,useContext,useEffect,useState,type ReactNode} from "react";
import {auth,type LoginProfile} from "../../../../shared/api/auth";

type Cart={ids:number[];ready:boolean;replace:(ids:number[])=>void;add:(ids:number[])=>void;remove:(ids:number[])=>void};
const CartContext=createContext<Cart|null>(null);
const normalize=(ids:number[])=>[...new Set(ids.filter(id=>Number.isSafeInteger(id)&&id>0))];
function read(key:string):number[]{
 const value=JSON.parse(localStorage.getItem(key)??"[]");
 return Array.isArray(value)?normalize(value):[];
}
/** 三个教师页面共享选题，只存题目 ID；按登录账号隔离，保存试卷仍由后端校验。 */
export function QuestionCartProvider({children}:{children:ReactNode}){
 const [ids,setIds]=useState<number[]>([]),[key,setKey]=useState(""),[error,setError]=useState("");
 useEffect(()=>{let active=true;
  auth<LoginProfile>("me").then(p=>{if(!active||p.role!=="teacher")return;
   const k=`bio-ai:question-cart:v1:${p.id}`;
   try{setIds(read(k));}catch{setError("无法读取已选题目，请检查浏览器存储设置。");}
   setKey(k);
  }).catch(()=>{if(active)setError("购物车加载失败，请刷新页面重试。");});
  return ()=>{active=false;};
 },[]);
 useEffect(()=>{if(!key)return;
  const sync=(e:StorageEvent)=>{if(e.key===key){try{setIds(read(key));}catch{setError("购物车同步失败，请刷新重试。");}}};
  addEventListener("storage",sync);return ()=>removeEventListener("storage",sync);
 },[key]);
 function update(change:(current:number[])=>number[]){if(!key)return;
  try{const clean=normalize(change(read(key)));localStorage.setItem(key,JSON.stringify(clean));setIds(clean);setError("");}catch{setError("购物车未保存：浏览器存储不可用，请检查设置。");}
 }
 return <CartContext.Provider value={{ids,ready:!!key,replace:next=>update(()=>next),add:next=>update(current=>[...current,...next]),remove:removed=>update(current=>current.filter(id=>!removed.includes(id)))}}>
  {children}
  <div className="fixed bottom-6 right-5 z-40 flex max-w-[calc(100vw-40px)] flex-col items-end gap-2">
   {error&&<p role="alert" className="rounded-xl border border-red-200 bg-white p-3 text-sm text-red-600 shadow-lg">{error}</p>}
   <a href="/teacher/exams#compose" aria-label={`选题购物车，已选 ${ids.length} 题，前往组卷与发布`} className="flex items-center gap-3 rounded-2xl border border-blue-500 bg-blue-600 px-5 py-3 text-white shadow-xl shadow-blue-900/20 transition hover:-translate-y-1 hover:bg-blue-700 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-blue-600">
    <svg aria-hidden="true" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M3 3h2l3 12h10l3-9H6M9 19h.01M18 19h.01" strokeLinecap="round" strokeLinejoin="round"/><circle cx="9" cy="19" r="1"/><circle cx="18" cy="19" r="1"/></svg>
    <span><span className="block text-sm font-semibold">选题购物车</span><span className="block text-xs text-blue-100">检查题目 · 前往组卷</span></span><span className="min-w-8 rounded-lg bg-white px-2 py-1 text-center font-bold text-blue-700" aria-live="polite">{ids.length}</span>
   </a>
  </div>
 </CartContext.Provider>;
}
export function useQuestionCart(){const cart=useContext(CartContext);if(!cart)throw new Error("缺少教师选题购物车");return cart;}
