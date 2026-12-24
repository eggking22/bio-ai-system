import {useQuestionCart} from "../../components/exams/QuestionCart";
import {useEffect,useState} from "react";
import Navigation from "../../../../shared/components/ui/Navigation";
import {ListQuestionsMessage} from "../../apis/questions/ListQuestionsMessage";
import type {Question,QuestionFilters} from "../../../../shared/objects/questions/Question";
const initial:QuestionFilters={difficulty:null,status:null,source:null,search:""};
const labels:Record<string,string>={easy:"简单",medium:"中等",hard:"困难",pending:"待审核",approved:"已通过",rejected:"已拒绝",manual:"人工录入",real_exam:"真题",ai_generated:"AI 生成"};
type State={status:"loading"}|{status:"error";message:string}|{status:"ready";questions:Question[]};
export default function QuestionBankPage(){
 const cart=useQuestionCart();
 const [filters,setFilters]=useState(initial),[state,setState]=useState<State>({status:"loading"}),[revision,setRevision]=useState(0);
 useEffect(()=>{const c=new AbortController();setState({status:"loading"});
 const timer=setTimeout(()=>new ListQuestionsMessage(filters).send(c.signal).then(r=>setState({status:"ready",questions:r.questions})).catch(e=>{if(e.name!=="AbortError")setState({status:"error",message:e.message});}),200);
 return ()=>{clearTimeout(timer);c.abort();};},[filters,revision]);
 return <main className="min-h-screen bg-[#f4f6fb] text-slate-800"><Navigation/>
 <div className="mx-auto max-w-[1100px] px-5 pb-32 pt-8">
 <h1 className="text-2xl font-semibold">题库管理</h1><p className="mb-6 mt-2 text-sm text-slate-500">浏览单句判断题，按难度、审核状态与来源筛选。</p>
 <section aria-label="筛选条件" className="mb-6 grid gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:grid-cols-4">
 {(["difficulty","status","source"] as const).map((field)=><label key={field} className="text-xs text-slate-500">{{difficulty:"难度",status:"状态",source:"来源"}[field]}
 <select value={filters[field]??""} onChange={e=>setFilters({...filters,[field]:e.target.value||null})} className="mt-2 block w-full rounded-lg border border-slate-200 bg-white p-2 text-sm text-slate-800">
 <option value="">全部</option>{({difficulty:["easy","medium","hard"],status:["pending","approved","rejected"],source:["manual","real_exam","ai_generated"]}[field]).map(v=><option key={v} value={v}>{labels[v]}</option>)}</select></label>)}
 <label className="text-xs text-slate-500">搜索题目<input type="search" value={filters.search} onChange={e=>setFilters({...filters,search:e.target.value})} placeholder="输入题目关键词" className="mt-2 block w-full rounded-lg border border-slate-200 p-2 text-sm text-slate-800"/></label>
 <button className="justify-self-start text-sm text-blue-600" onClick={()=>setFilters(initial)}>重置筛选</button>
 </section>
 {state.status==="loading"?<p role="status" className="py-16 text-center text-slate-500">正在加载题库…</p>:state.status==="error"?<div role="alert">{state.message}<button className="ml-4 text-blue-600" onClick={()=>setRevision(x=>x+1)}>重试</button></div>:<>
 <div className="mb-4 flex flex-wrap items-center justify-between gap-3 rounded-xl border border-blue-100 bg-blue-50/70 px-4 py-3"><p className="text-sm text-slate-600">共 <strong>{state.questions.length}</strong> 道题目 · 勾选后加入组卷购物车</p><label className="flex cursor-pointer items-center gap-2 text-sm font-medium text-blue-700"><input type="checkbox" className="h-4 w-4 accent-blue-600" disabled={!cart.ready||!state.questions.length} checked={state.questions.length>0&&state.questions.every(q=>cart.ids.includes(q.id.value))} onChange={e=>e.target.checked?cart.add(state.questions.map(q=>q.id.value)):cart.remove(state.questions.map(q=>q.id.value))}/>全选当前筛选结果</label></div>
 {state.questions.length===0?<div className="rounded-xl border border-slate-200 bg-white p-16 text-center text-slate-500">没有符合条件的题目</div>:state.questions.map(q=><article key={q.id.value} className="mb-3 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
 <div className="mb-3 flex flex-wrap items-center gap-2 text-xs"><span className="text-slate-400">#{q.id.value}</span>{[q.content.difficulty,q.reviewStatus,q.provenance.source].map(v=><span key={v} className={"rounded-full px-2 py-1 "+(v==="pending"?"bg-amber-50 text-amber-700":"bg-blue-50 text-blue-700")}>{labels[v]}</span>)}<span className="rounded-full bg-slate-100 px-2 py-1 text-slate-500">{q.content.cognitiveLevel.toUpperCase()}{q.content.cognitiveLevel==="l0"?" · 未分类":""}</span><label className="ml-auto flex cursor-pointer items-center gap-2 rounded-lg bg-blue-50 px-3 py-2 font-medium text-blue-700"><input aria-label={`选择题目 ${q.id.value}`} type="checkbox" className="h-4 w-4 accent-blue-600" disabled={!cart.ready} checked={cart.ids.includes(q.id.value)} onChange={e=>e.target.checked?cart.add([q.id.value]):cart.remove([q.id.value])}/>{cart.ids.includes(q.id.value)?"已加入购物车":"加入购物车"}</label></div>
 <p className="text-sm leading-7">{q.content.body.statement}</p>
 <details className="mt-3 text-sm"><summary className="cursor-pointer text-blue-600">查看答案与解析</summary><p className="mt-3">答案：{q.content.body.answer?"正确":"错误"}</p><p className="mt-2 whitespace-pre-wrap leading-6 text-slate-500">{q.content.explanation??"暂无解析"}</p></details>
 </article>)}</>}
 </div></main>;
}

