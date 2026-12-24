import {ReviewQuestionMessage} from "../../../apis/review/ReviewQuestionMessage";
import {PublishExamMessage} from "../../../apis/exams/PublishExamMessage";
import {WithdrawExamMessage} from "../../../apis/exams/WithdrawExamMessage";
import type {useExamWorkspace} from "../hooks/useExamWorkspace";
const field="rounded-lg border border-slate-200 bg-white p-2";
const button="rounded-lg bg-blue-600 px-4 py-2 text-white disabled:opacity-40";
const statusName={draft:"草稿",published:"已发布",withdrawn:"已撤回"};
export default function PublishPanel({workspace}:{workspace:ReturnType<typeof useExamWorkspace>}){
 const {detail,setDetail,confirmed,setConfirmed,allStudents,setAllStudents,studentIds,setStudentIds,allowRepeat,setAllowRepeat,deadline,setDeadline,students,busy,run,refresh,setNotice}=workspace;
 if(!detail)return null;
 return (
 <section className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"><h2 className="font-semibold">{detail.exam.name} · {statusName[detail.exam.status]}</h2><p className="text-sm text-slate-500">保存后的题目、顺序和分值固定；需要修改时请重新组卷。</p>{detail.questions.map(q=><details key={q.questionId.value} className="rounded border p-3"><summary>第 {q.order} 题 · {q.score} 分 · {q.snapshot.body.statement}</summary><p className="mt-2 text-sm">答案：{q.snapshot.body.answer?"正确":"错误"} · {q.snapshot.explanation??"无解析"}</p>{detail.exam.status==="draft"&&<button disabled={busy} className="mt-3 text-sm text-blue-700" onClick={()=>{if(window.confirm("确认已检查此题的快照，并将对应题目审核通过？"))void run(async()=>{await new ReviewQuestionMessage(q.questionId,"approve",q.snapshot).send();setNotice(`第 ${q.order} 题审核通过，已保存审核日志；试卷尚未发布。`);});}}>确认审核通过此题</button>}</details>)}
 {detail.exam.status==="draft"&&<fieldset disabled={busy} className="space-y-4 border-t pt-4"><h3 className="font-semibold">发布设置</h3><label className="block">分发范围 <select className={field} value={allStudents?"all":"selected"} onChange={e=>setAllStudents(e.target.value==="all")}><option value="all">全体学生（含之后注册的学生）</option><option value="selected">指定学生</option></select></label>
 {!allStudents&&<div className="flex flex-wrap gap-4">{students.map(s=><label key={s.id}><input type="checkbox" checked={studentIds.includes(s.id)} onChange={e=>setStudentIds(ids=>e.target.checked?[...ids,s.id]:ids.filter(id=>id!==s.id))}/> {s.username}</label>)}</div>}
 <label className="block"><input type="checkbox" checked={allowRepeat} onChange={e=>setAllowRepeat(e.target.checked)}/> 允许重复作答（每次提交均计入学习记录）</label><label className="block">截止时间（选填，按本地时间输入） <input className={field} type="datetime-local" value={deadline} onChange={e=>setDeadline(e.target.value)}/></label>
 <label className="block"><input type="checkbox" checked={confirmed} onChange={e=>setConfirmed(e.target.checked)}/> 我已检查题目快照和分发范围，确认向学生发布</label><button className={button} disabled={!confirmed||(!allStudents&&!studentIds.length)} onClick={()=>void run(async()=>{const exam=await new PublishExamMessage(detail.exam.id.value,allStudents,allStudents?[]:studentIds,allowRepeat,deadline?new Date(deadline).toISOString():null).send();setDetail({...detail,exam});await refresh();setNotice("试卷已发布，获授权学生现在可见。");})}>确认发布试卷</button></fieldset>}
 {detail.exam.publication&&<p className="text-sm">{detail.exam.publication.allStudents?"全体学生":`指定 ${detail.exam.publication.studentIds.length} 名学生`} · {detail.exam.publication.allowRepeat?"可重复作答":"每人一次"} · 截止：{detail.exam.publication.deadline?new Date(detail.exam.publication.deadline).toLocaleString():"不限"}</p>}
 {detail.exam.status==="published"&&<button disabled={busy} className="text-red-600" onClick={()=>{if(window.confirm("撤回后学生不能继续提交，历史记录保留，且此试卷不能重新发布。确认撤回？"))void run(async()=>{const exam=await new WithdrawExamMessage(detail.exam.id.value).send();setDetail({...detail,exam});await refresh();setNotice("已撤回，历史答题记录保留。");});}}>撤回试卷</button>}</section>
 );
}
