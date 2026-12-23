import {useState} from "react";
export type KnowledgeNode={id:string;name:string;domain:string;depth:number;parentId:string|null};
/** 按学科展示节点，搜索跨学科生效；片段数只统计当前教材的直接绑定。 */
export default function SubjectNodePicker({nodes,selected,counts,onChange}:{nodes:KnowledgeNode[];selected:string[];counts:Record<string,number>;onChange:(ids:string[])=>void}){
 const [query,setQuery]=useState("");
 const domains=[...new Set(nodes.map(n=>n.domain||"未分类学科"))].sort((a,b)=>{
  const available=(domain:string)=>nodes.some(n=>n.domain===domain&&(counts[n.id]??0)>0);
  return Number(available(b))-Number(available(a))||a.localeCompare(b,"zh-CN");
 });
 const matches=nodes.filter(n=>n.name.includes(query.trim())||n.domain.includes(query.trim()));
 return <div className="space-y-3">
 <div className="flex flex-wrap items-center gap-3"><input aria-label="筛选知识节点" className="min-w-0 flex-1 rounded-lg border border-slate-200 p-2" placeholder="搜索节点名称或学科" value={query} onChange={e=>setQuery(e.target.value)}/><span className="text-sm text-slate-500">已选 {selected.length} 个节点</span><button type="button" disabled={!selected.length} className="text-sm text-blue-600 disabled:opacity-40" onClick={()=>onChange([])}>清空节点</button></div>
 {domains.map(domain=>{
  const all=nodes.filter(n=>(n.domain||"未分类学科")===domain);
  const visible=matches.filter(n=>(n.domain||"未分类学科")===domain);
  if(!visible.length)return null;
  const count=all.filter(n=>selected.includes(n.id)).length;
  const bound=all.filter(n=>(counts[n.id]??0)>0).length;
  return <details key={domain+Boolean(query.trim())} open={query.trim()?true:bound>0||count>0} className="overflow-hidden rounded-lg border border-slate-200">
   <summary className="cursor-pointer bg-slate-50 px-4 py-3 text-sm font-medium"><span>{domain}</span><span className="ml-3 font-normal text-slate-500">{visible.length} 个节点 · {bound} 个有绑定片段{count>0?` · 已选 ${count}`:""}</span></summary>
   <div className="grid max-h-80 gap-2 overflow-auto p-3 sm:grid-cols-2">{visible.map(n=><label key={n.id} className={"flex cursor-pointer items-start gap-2 rounded-lg border p-3 text-sm "+(selected.includes(n.id)?"border-blue-300 bg-blue-50":"border-transparent hover:bg-slate-50")}>
    <input type="checkbox" className="mt-1" checked={selected.includes(n.id)} onChange={e=>onChange(e.target.checked?[...selected,n.id]:selected.filter(id=>id!==n.id))}/>
    <span className="flex-1">{n.name}<span className="ml-2 text-xs text-slate-400">第 {n.depth} 层</span></span><span className="whitespace-nowrap text-xs text-slate-500">{counts[n.id]??0} 片段</span>
   </label>)}</div>
  </details>;
 })}
 {!matches.length&&<p className="py-4 text-sm text-slate-500">没有匹配的学科或节点。</p>}
 </div>;
}
