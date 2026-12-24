import type {useExamWorkspace} from "../hooks/useExamWorkspace";
const field="rounded-lg border border-slate-200 bg-white p-2 text-sm focus:outline-blue-500";
const button="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white disabled:opacity-40";
export default function SelectionPanel({workspace}:{workspace:ReturnType<typeof useExamWorkspace>}){
 const {spec,setSpec,nodes,busy,cart,generate}=workspace;
 return <details className="group rounded-2xl border border-slate-200 bg-white shadow-sm"><summary className="cursor-pointer px-6 py-5 font-semibold">按条件自动选题 <span className="ml-2 text-xs font-normal text-slate-500">知识节点 / 难度 / 状态 / 来源</span></summary><form className="border-t border-slate-100 p-6" onSubmit={e=>{e.preventDefault();void generate(false);}}>
<fieldset disabled={busy||!cart.ready} className="space-y-4"><h2 className="font-semibold">按条件抽题</h2>
 <label className="block">知识节点（可多选；不选表示全部，按直接挂载筛选）<select multiple className={field+" mt-2 h-40 w-full"} value={spec.nodeIds.map(n=>n.value)} onChange={e=>setSpec({...spec,nodeIds:Array.from(e.target.selectedOptions).map(o=>({value:o.value}))})}>{[...new Set(nodes.map(n=>n.domain))].map(domain=><optgroup key={domain} label={domain}>{nodes.filter(n=>n.domain===domain).map(n=><option key={n.id} value={n.id}>{n.name}</option>)}</optgroup>)}</select></label>
 <div className="flex flex-wrap gap-4"><label>难度 <select className={field} value={spec.difficulty??""} onChange={e=>setSpec({...spec,difficulty:e.target.value||null})}><option value="">不限</option><option value="easy">简单</option><option value="medium">中等</option><option value="hard">困难</option></select></label>
 <label>题目状态 <select className={field} value={spec.reviewStatus??""} onChange={e=>setSpec({...spec,reviewStatus:e.target.value||null})}><option value="">不限</option><option value="approved">审核通过</option><option value="pending">待审核</option><option value="rejected">已拒绝（只预览）</option></select></label>
 <label>来源 <select className={field} value={spec.source??""} onChange={e=>setSpec({...spec,source:e.target.value||null})}><option value="">不限</option><option value="real_exam">真题</option><option value="ai_generated">AI 生成</option><option value="manual">人工录入</option></select></label>
 <label>数量 <input className={field+" w-24"} type="number" required min={1} max={100} value={spec.totalQuestions} onChange={e=>setSpec({...spec,totalQuestions:Number(e.target.value)})}/></label>
 <label className="flex items-center gap-2"><input type="checkbox" checked={spec.includeRealExams} onChange={e=>setSpec({...spec,includeRealExams:e.target.checked})}/>包含真题</label></div>
 <div className="flex flex-wrap gap-3"><button className={button}>{busy?"正在抽题…":"抽取并加入购物车"}</button><button type="button" disabled={busy||!cart.ids.length} className="rounded-lg border border-slate-200 px-4 py-2 text-slate-600 disabled:opacity-40" onClick={()=>{if(window.confirm("重新抽题将替换购物车内全部题目，是否继续？"))void generate(true);}}>重新抽题并替换</button></div></fieldset></form>
 </details>;
}
