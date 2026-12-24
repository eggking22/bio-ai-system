import {useEffect,useState} from "react";
import Navigation from "../../../../shared/components/ui/Navigation";
import type {StudentExam,ExamAttempt} from "../../../../shared/objects/exams/ExamTypes";
import {ListStudentExamsMessage} from "../../apis/exams/ListStudentExamsMessage";
import {GetStudentExamMessage} from "../../apis/exams/GetStudentExamMessage";
import {SubmitExamMessage} from "../../apis/exams/SubmitExamMessage";
const button="rounded-lg bg-blue-600 px-4 py-2 text-white disabled:opacity-40";
/** 列表与详情都由后端裁剪；答案和解析只在提交后的结果中出现。 */
export default function ExamsPage(){
 const [exams,setExams]=useState<StudentExam[]>([]),[exam,setExam]=useState<StudentExam|null>(null),[answers,setAnswers]=useState<Record<number,boolean>>({});
 const [result,setResult]=useState<ExamAttempt|null>(null),[key,setKey]=useState(crypto.randomUUID()),[busy,setBusy]=useState(false),[error,setError]=useState("");
 async function refresh(){setExams(await new ListStudentExamsMessage().send());}
 useEffect(()=>{refresh().catch(e=>setError(e.message));},[]);
 async function run(action:()=>Promise<void>){setBusy(true);setError("");try{await action();}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
 return <main className="min-h-screen bg-[#f4f6fb] text-slate-800"><Navigation/><div className="mx-auto max-w-4xl space-y-5 px-5 py-8"><h1 className="text-2xl font-semibold">我的试卷</h1><p className="text-sm text-slate-500">这里只显示教师已发布并分配给你的试卷。</p>{error&&<p role="alert" className="text-red-600">{error}</p>}
 <button className="text-blue-600" disabled={busy} onClick={()=>void run(refresh)}>刷新试卷</button>
 {!exams.length&&<p className="rounded-xl border bg-white p-5">暂无已发布的试卷。</p>}
 {exams.map(e=><article key={e.id} className="flex flex-wrap items-center justify-between gap-3 rounded-xl border bg-white p-5"><div><h2 className="font-semibold">{e.name}</h2><p className="mt-2 text-sm text-slate-500">{e.questions.length} 题 · 已提交 {e.attempts} 次 · {e.allowRepeat?"可重复":"每人一次"} · 截止：{e.deadline?new Date(e.deadline).toLocaleString():"不限"}</p></div><button className={button} disabled={busy||!e.canSubmit} onClick={()=>void run(async()=>{if(exam&&!result&&Object.keys(answers).length&&!window.confirm("切换试卷会清空尚未提交的答案，是否继续？"))return;setExam(await new GetStudentExamMessage(e.id).send());setAnswers({});setResult(null);setKey(crypto.randomUUID());})}>{e.canSubmit?"开始作答":"已截止或已完成"}</button></article>)}
 {exam&&<form className="space-y-4" onSubmit={e=>{e.preventDefault();if(!window.confirm("确认提交本次答案？提交后将记录成绩并更新学习记录。"))return;void run(async()=>{const attempt=await new SubmitExamMessage(exam.id,key,exam.questions.map(q=>({questionId:q.questionId,selected:answers[q.questionId]}))).send();setResult(attempt);await refresh();});}}><h2 className="text-xl font-semibold">{exam.name}</h2>{exam.description&&<p>{exam.description}</p>}<fieldset disabled={busy||!!result} className="space-y-4">{exam.questions.map(q=><article key={q.questionId} className="rounded-xl border bg-white p-5"><p className="mb-3">{q.order}. {q.statement} <span className="text-sm text-slate-400">（{q.score} 分）</span></p><div className="flex gap-5">{[true,false].map(value=><label key={String(value)}><input required type="radio" name={String(q.questionId)} checked={answers[q.questionId]===value} onChange={()=>setAnswers(a=>({...a,[q.questionId]:value}))}/> {value?"正确":"错误"}</label>)}</div></article>)}</fieldset><p>已回答 {Object.keys(answers).length} / {exam.questions.length} 题</p>{!result&&<button className={button} disabled={busy||!exam.canSubmit||Object.keys(answers).length!==exam.questions.length}>{busy?"提交中…":"提交答案"}</button>}</form>}
 {result&&<section className="space-y-3 rounded-xl border bg-white p-5"><h2 className="text-xl font-semibold">本次得分 {result.score} / {result.totalScore}</h2><p className="text-sm text-slate-500">答题记录、掌握度和错题本已一并更新。</p>{result.results.map((r,i)=><div key={r.questionId} className="border-t pt-3"><p>第 {i+1} 题：{r.correct?"答对":"答错"} · 标准答案：{r.answer?"正确":"错误"}</p><p className="mt-2 text-sm text-slate-500">{r.explanation??"暂无解析"}</p></div>)}</section>}
 </div></main>;
}
