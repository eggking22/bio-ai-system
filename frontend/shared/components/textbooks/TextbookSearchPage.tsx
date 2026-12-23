import {useState,useEffect} from "react";
import Navigation from "../ui/Navigation";
import {send} from "../../api/send";
type Book={id:{value:string};title:string;domain:string};
type Hit={chunk:{id:{value:string};text:string;breadcrumb:string[];pages:number[]};score:number;rank:number};
type Result={query:string;hits:Hit[];numChunks:number;latencyMs:number};
type State={status:"idle"|"loading"}|{status:"error";message:string}|{status:"ready";data:Result};
/** 两端共用检索视图，教材正文由后端数据库提供。 */
export default function TextbookSearchPage(){
 const [books,setBooks]=useState<Book[]>([]),[book,setBook]=useState(""),[query,setQuery]=useState(""),[mode,setMode]=useState("sparse"),[state,setState]=useState<State>({status:"idle"});
 useEffect(()=>{send<Book[]>("ListTextbooksMessage",{}).then(data=>{setBooks(data);setBook(data[0]?.id.value??"");}).catch(e=>setState({status:"error",message:e.message}));},[]);
 return <main className="min-h-screen bg-[#f4f6fb] text-slate-800"><Navigation/><div className="mx-auto max-w-5xl px-5 py-8">
 <h1 className="text-2xl font-semibold">教材关键词检索</h1>
 <p className="mt-2 mb-6 text-sm text-slate-500">检索教材片段，查看章节路径与页码。当前向量为离线 hash 向量，不具备语义理解能力；关键词查询建议使用 BM25。</p>
 <form className="space-y-4 rounded-xl border border-slate-200 bg-white p-5" onSubmit={async e=>{e.preventDefault();setState({status:"loading"});try{const data=await send<Result>("SearchTextbookMessage",{query,textbookId:{value:book},mode,topK:10});setState({status:"ready",data});}catch(e){setState({status:"error",message:(e as Error).message});}}}>
 <div className="flex flex-wrap gap-4"><label>教材<select aria-label="教材" value={book} onChange={e=>setBook(e.target.value)} className="ml-2 rounded border border-slate-200 p-2">{books.map(b=><option key={b.id.value} value={b.id.value}>{b.title}</option>)}</select></label>
 <label>检索方式<select aria-label="检索方式" value={mode} onChange={e=>setMode(e.target.value)} className="ml-2 rounded border border-slate-200 p-2"><option value="sparse">BM25 关键词</option><option value="dense">向量检索</option><option value="hybrid">混合排序 RRF</option></select></label></div>
 <div className="flex gap-3"><input aria-label="教材关键词" required maxLength={1000} value={query} onChange={e=>setQuery(e.target.value)} placeholder="输入教材关键词，如细胞膜" className="min-w-0 flex-1 rounded-lg border border-slate-200 p-3"/><button disabled={!book||state.status==="loading"} className="rounded-lg bg-blue-600 px-6 text-white disabled:opacity-50">检索</button></div></form>
 {state.status==="loading"&&<p role="status" className="py-8">正在检索…</p>}
 {state.status==="error"&&<p role="alert" className="py-8 text-red-600">{state.message}</p>}
 {state.status==="ready"&&<section><p className="my-5 text-sm text-slate-500">命中 {state.data.hits.length} 个片段 · {state.data.latencyMs} ms</p>{state.data.hits.length===0?<p>没有找到相关教材片段，请调整关键词。</p>:state.data.hits.map(hit=><article key={hit.chunk.id.value} className="mb-4 rounded-xl border border-slate-200 bg-white p-5"><p className="text-sm text-blue-700">{hit.rank}. {hit.chunk.breadcrumb.join(" › ")||"未分节内容"}</p><p className="mt-2 text-xs text-slate-500">页码：{hit.chunk.pages.join("、")||"未标注"} · 得分 {hit.score.toFixed(4)}</p><p className="mt-4 whitespace-pre-wrap text-sm leading-7">{hit.chunk.text}</p></article>)}</section>}
 </div></main>;
}
