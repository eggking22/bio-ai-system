import {useQuestionCart} from "../../components/exams/QuestionCart";
import {useEffect,useState} from "react";
import type {GraphNode,GraphResponse,GraphQuestion} from "../../../../shared/objects/knowledge/Graph";
import {GetGraphMessage} from "../../apis/knowledge/GetGraphMessage";
import {GetNodeQuestionsMessage} from "../../apis/knowledge/GetNodeQuestionsMessage";
import GraphCanvas from "./components/GraphCanvas";
import {subtree} from "./functions/graph";
import Navigation from "../../../../shared/components/ui/Navigation";
type QuestionsState={status:"loading"}|{status:"ready";data:GraphQuestion[]}|{status:"error";message:string};
export default function KnowledgeGraphPage(){
 const cart=useQuestionCart();
 const [graph,setGraph]=useState<GraphResponse|null>(null),[error,setError]=useState("");
 const [expanded,setExpanded]=useState<Set<string>>(new Set()),[selected,setSelected]=useState<GraphNode|null>(null);
 const [questions,setQuestions]=useState<QuestionsState>({status:"ready",data:[]});
 useEffect(()=>{const c=new AbortController();new GetGraphMessage().send(c.signal).then(setGraph).catch(e=>{if(e.name!=="AbortError")setError(e.message);});return ()=>c.abort();},[]);
 useEffect(()=>{if(!selected||!graph)return;const c=new AbortController();setQuestions({status:"loading"});
 new GetNodeQuestionsMessage(subtree(graph.nodes,selected.id)).send(c.signal).then(r=>setQuestions({status:"ready",data:r.questions})).catch(e=>{if(e.name!=="AbortError")setQuestions({status:"error",message:e.message});});return ()=>c.abort();},[selected,graph]);
 const toggle=(id:string)=>setExpanded(old=>{const next=new Set(old);next.has(id)?next.delete(id):next.add(id);return next;});
 return <main className="h-screen overflow-hidden bg-[#f4f6fb] font-sans text-slate-800">
  <Navigation/>
  <div className="relative h-[calc(100vh-4rem)] bg-[radial-gradient(circle,#ffffff,#eef2f7)]">
   {graph?<GraphCanvas nodes={graph.nodes} links={graph.links} expanded={expanded} selected={selected?.id??null} onSelect={setSelected} onToggle={toggle}/>:<div className="grid h-full place-items-center text-slate-500">{error?<div role="alert">{error}<button className="ml-4 text-blue-600" onClick={()=>location.reload()}>重试</button></div>:"正在加载知识图谱…"}</div>}
   <aside className="absolute left-5 top-5 w-60 rounded-xl border border-slate-200 bg-white/95 p-4 shadow-sm">
    <h1 className="font-semibold">知识地图</h1><p className="mt-2 text-xs leading-6 text-slate-500">双击学科展开章节<br/>双击章节继续探索<br/>单击节点查看关联题目<br/>拖动节点 · 滚轮缩放</p>
    <div className="mt-3 border-t border-slate-100 pt-3 text-xs text-slate-500">{graph?new Set(graph.nodes.map(n=>n.domain)).size:0} 个学科 · {graph?.nodes.length??0} 个知识节点</div>
    <button onClick={()=>{setExpanded(new Set());setSelected(null);}} className="mt-4 rounded-lg bg-slate-100 px-3 py-2 text-xs hover:bg-slate-200">收起全部</button>
   </aside>
   <div className="absolute bottom-5 left-5 rounded-xl border border-slate-200 bg-white/95 px-4 py-3 text-xs text-slate-500">━━ 所属关系　┄┄ 相关知识　<span className="text-amber-500">━━ 先修关系</span></div>
   {selected&&<aside className="absolute bottom-28 right-5 top-5 flex w-[min(380px,calc(100vw-40px))] flex-col rounded-2xl border border-slate-200 bg-white/95 p-5 shadow-xl">
    <div className="flex items-start justify-between"><div><p className="text-xs text-blue-600">{selected.domain}</p><h2 className="mt-2 text-lg font-semibold">{selected.name}</h2></div><button aria-label="关闭题目面板" onClick={()=>setSelected(null)} className="px-2 text-xl text-slate-400">×</button></div>
    <button onClick={()=>toggle(selected.id)} className="mt-4 self-start rounded-lg bg-blue-50 px-3 py-2 text-xs text-blue-600">{expanded.has(selected.id)?"收起下级节点":"展开下级节点"}</button>
    <div className="my-4 space-y-3 border-b border-slate-100 pb-4"><p className="text-xs text-slate-500">当前节点及全部子节点关联的题目 · 自动去重</p>
    {questions.status==="ready"&&questions.data.length>0&&<label className="flex cursor-pointer items-center gap-2 rounded-lg bg-blue-50 p-3 text-sm font-medium text-blue-700"><input type="checkbox" className="h-4 w-4 accent-blue-600" disabled={!cart.ready} checked={questions.data.every(q=>cart.ids.includes(q.id))} onChange={e=>e.target.checked?cart.add(questions.data.map(q=>q.id)):cart.remove(questions.data.map(q=>q.id))}/>全选加入购物车（{questions.data.length} 题）</label>}</div>
    <div className="overflow-y-auto">{questions.status==="loading"?<p className="text-sm text-slate-500">正在加载题目…</p>:questions.status==="error"?<p role="alert" className="text-sm text-red-600">{questions.message}</p>:questions.data.length===0?<div className="py-14 text-center"><div className="mb-3 text-3xl text-slate-300">◇</div><p className="text-sm text-slate-500">暂无关联题目</p><p className="mt-2 text-xs text-slate-400">题目挂载后会自动显示在这里</p></div>:questions.data.map((q,i)=><article key={q.id} className="mb-3 rounded-xl border border-slate-200 p-4"><div className="mb-2 flex items-center justify-between gap-2 text-xs text-slate-400"><span>判断题 {i+1} · {{easy:"简单",medium:"中等",hard:"困难"}[q.difficulty]??q.difficulty}</span><label className="flex cursor-pointer items-center gap-1 text-blue-600"><input aria-label={`选择题目 ${q.id}`} type="checkbox" className="h-4 w-4 accent-blue-600" disabled={!cart.ready} checked={cart.ids.includes(q.id)} onChange={e=>e.target.checked?cart.add([q.id]):cart.remove([q.id])}/>{cart.ids.includes(q.id)?"已加入":"加入组卷"}</label></div><p className="text-sm leading-6">{q.statement}</p></article>)}</div>
   </aside>}
  </div>
 </main>;
}
