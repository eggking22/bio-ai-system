import Navigation from "../../../../shared/components/ui/Navigation";
import {useExamWorkspace} from "./hooks/useExamWorkspace";
import SelectionPanel from "./components/SelectionPanel";
import DraftPanel from "./components/DraftPanel";
import ExamLibrary from "./components/ExamLibrary";
import PublishPanel from "./components/PublishPanel";

export default function ExamsPage(){
 const workspace=useExamWorkspace();
 return <main className="min-h-screen bg-[#f4f6fb] text-slate-800"><Navigation/>
  <div className="mx-auto max-w-7xl px-5 pb-32 pt-8 sm:px-8">
   <header className="mb-7 flex flex-wrap items-end justify-between gap-5"><div><p className="mb-2 text-xs font-semibold tracking-widest text-blue-600">教师工作台 / 试卷</p><h1 className="text-3xl font-semibold tracking-tight">组卷与发布</h1><p className="mt-3 text-sm text-slate-500">从选题到发布，在这里完成每一份练习。</p></div><div className="flex gap-3"><a className="rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium shadow-sm hover:border-blue-300" href="/teacher/graph">知识节点选题 ↗</a><a className="rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium shadow-sm hover:border-blue-300" href="/teacher/question-bank">题库选题 ↗</a></div></header>
   <div className="mb-7 grid gap-3 sm:grid-cols-3">{[["购物车待组卷",workspace.cart.ids.length,"bg-blue-50 text-blue-600"],["草稿待发布",workspace.exams.filter(e=>e.status==="draft").length,"bg-amber-50 text-amber-600"],["已发布试卷",workspace.exams.filter(e=>e.status==="published").length,"bg-emerald-50 text-emerald-600"]].map(([label,count,color])=><div key={label} className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-5 py-4 shadow-sm"><span className="text-sm text-slate-500">{label}</span><span className={`grid h-11 min-w-11 place-items-center rounded-xl px-2 text-xl font-semibold ${color}`}>{count}</span></div>)}</div>
   <nav aria-label="试卷工作区" className="mb-6 flex gap-6 border-b border-slate-200">{[["compose","生成试卷"],["overview","试卷总览"]].map(([tab,label])=><a key={tab} href={`#${tab}`} aria-current={workspace.tab===tab?"page":undefined} className={`border-b-2 px-1 pb-4 text-sm font-semibold ${workspace.tab===tab?"border-blue-600 text-blue-600":"border-transparent text-slate-500 hover:text-blue-600"}`}>{label}</a>)}</nav>
   {workspace.error&&<div role="alert" className="mb-5 rounded-xl border border-red-100 bg-red-50 px-5 py-4 text-sm text-red-700">{workspace.error}<button className="ml-4 underline" onClick={()=>location.reload()}>刷新重试</button></div>}
   {workspace.notice&&<p role="status" className="mb-5 rounded-xl border border-emerald-100 bg-emerald-50 px-5 py-4 text-sm text-emerald-700">{workspace.notice}</p>}
   <div className="space-y-6">{workspace.tab==="compose"?<><SelectionPanel workspace={workspace}/><DraftPanel workspace={workspace}/></>:<><ExamLibrary workspace={workspace}/><PublishPanel workspace={workspace}/></>}</div>
  </div>
 </main>;
}
