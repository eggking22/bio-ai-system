import {useEffect,useState} from "react";
import {useQuestionCart} from "../../../components/exams/QuestionCart";
import type {Exam,ExamSpec,ExamDetail,BankQuestion,StudentProfile} from "../../../../../shared/objects/exams/ExamTypes";
import {GetGraphMessage} from "../../../apis/knowledge/GetGraphMessage";
import {ListQuestionsMessage} from "../../../apis/questions/ListQuestionsMessage";
import {GenerateExamMessage} from "../../../apis/exams/GenerateExamMessage";
import {SaveExamDraftMessage} from "../../../apis/exams/SaveExamDraftMessage";
import {ListTeacherExamsMessage} from "../../../apis/exams/ListTeacherExamsMessage";
import {GetTeacherExamMessage} from "../../../apis/exams/GetTeacherExamMessage";
import {ListExamStudentsMessage} from "../../../apis/exams/ListExamStudentsMessage";
import {ReviewQuestionMessage} from "../../../apis/review/ReviewQuestionMessage";

/** 选题 ID 以购物车为准；展示和保存使用本次读取的题库对象，后端再次校验快照。 */
export function useExamWorkspace(){
 const cart=useQuestionCart();
 const [tab,setTab]=useState<"compose"|"overview">(location.hash==="#overview"?"overview":"compose");
 const [spec,setSpec]=useState<ExamSpec>({nodeIds:[],difficulty:null,totalQuestions:10,reviewStatus:"approved",source:null,includeRealExams:true});
 const [nodes,setNodes]=useState<{id:string;name:string;domain:string}[]>([]),[students,setStudents]=useState<StudentProfile[]>([]);
 const [bank,setBank]=useState<BankQuestion[]>([]),[bankReady,setBankReady]=useState(false),[scores,setScores]=useState<Record<number,number>>({});
 const [exams,setExams]=useState<Exam[]>([]),[detail,setDetail]=useState<ExamDetail|null>(null);
 const [name,setName]=useState(""),[description,setDescription]=useState("");
 const [allStudents,setAllStudents]=useState(true),[studentIds,setStudentIds]=useState<number[]>([]),[allowRepeat,setAllowRepeat]=useState(false),[deadline,setDeadline]=useState(""),[confirmed,setConfirmed]=useState(false);
 const [busy,setBusy]=useState(false),[loading,setLoading]=useState(true),[error,setError]=useState(""),[notice,setNotice]=useState("");
 useEffect(()=>{let active=true;
  Promise.all([new GetGraphMessage().send(),new ListExamStudentsMessage().send(),new ListTeacherExamsMessage().send(),new ListQuestionsMessage({difficulty:null,status:null,source:null,search:""}).send()])
   .then(([g,s,e,q])=>{if(active){setNodes(g.nodes);setStudents(s);setExams(e);setBank(q.questions);setBankReady(true);setLoading(false);}})
   .catch(e=>{if(active){setError(e.message);setLoading(false);}});
  return ()=>{active=false;};
 },[]);
 useEffect(()=>{const change=()=>setTab(location.hash==="#overview"?"overview":"compose");addEventListener("hashchange",change);return ()=>removeEventListener("hashchange",change);},[]);
 const byId=new Map(bank.map(q=>[q.id.value,q]));
 const rows=cart.ids.flatMap(id=>{const question=byId.get(id);return question?[{question,score:scores[id]??1}]:[];});
 const missing=bankReady?cart.ids.filter(id=>!byId.has(id)):[];
 const totalScore=rows.reduce((sum,r)=>sum+r.score,0);
 const canSave=cart.ready&&bankReady&&!loading&&!busy&&!!name.trim()&&rows.length>0&&rows.length<=100&&!missing.length&&rows.every(r=>r.question.reviewStatus!=="rejected"&&Number.isFinite(r.score)&&r.score>0&&r.score<=1000&&Math.abs(r.score*100-Math.round(r.score*100))<1e-7);
 async function refresh(){setExams(await new ListTeacherExamsMessage().send());}
 async function run(action:()=>Promise<void>){setBusy(true);setError("");setNotice("");try{await action();}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
 function move(index:number,step:number){const next=[...cart.ids];const from=next.indexOf(rows[index].question.id.value),to=next.indexOf(rows[index+step].question.id.value);[next[from],next[to]]=[next[to],next[from]];cart.replace(next);}
 async function generate(replace:boolean){await run(async()=>{
  const result=await new GenerateExamMessage(spec).send();
  setBank(old=>[...old.filter(q=>!result.questions.some(n=>n.id.value===q.id.value)),...result.questions]);
  const ids=result.questions.map(q=>q.id.value);
  const added=ids.filter(id=>!cart.ids.includes(id)).length;
  if(replace){cart.replace(ids);setScores({});}else cart.add(ids);
  setNotice(`${result.message??`抽取 ${result.actual} 题。`} ${replace?"已替换购物车。":`新增 ${added} 题，重复题目已跳过。`}`);
 });}
 async function save(){if(!canSave)return;await run(async()=>{
  // 购物车允许混合节点、题库和随机抽题；保存实际选题，不将某次筛选条件错误套用于整卷。
  const selection:ExamSpec={nodeIds:[],difficulty:null,totalQuestions:rows.length,reviewStatus:null,source:null,includeRealExams:true};
  const saved=await new SaveExamDraftMessage(name,description||null,selection,rows.map(r=>({questionId:r.question.id,score:r.score,expectedContent:r.question.content}))).send();
  setDetail(saved);setConfirmed(false);setAllStudents(true);setStudentIds([]);setAllowRepeat(false);setDeadline("");cart.remove(rows.map(r=>r.question.id.value));setScores({});setName("");setDescription("");setTab("overview");location.hash="overview";
  setExams(old=>[saved.exam,...old]);setNotice("草稿已保存，学生暂不可见。请检查快照并确认发布。");
 });}
 async function open(exam:Exam){await run(async()=>{setDetail(await new GetTeacherExamMessage(exam.id.value).send());setConfirmed(false);setAllStudents(true);setStudentIds([]);setAllowRepeat(false);setDeadline("");});}
 async function approve(question:BankQuestion){if(!window.confirm("确认已检查题干、答案与解析，将此题审核通过？"))return;await run(async()=>{const q=await new ReviewQuestionMessage(question.id,"approve",question.content).send();setBank(old=>old.map(item=>item.id.value===q.id.value?q:item));setNotice("本题已审核通过；保存和发布试卷仍需单独确认。");});}
 return {cart,tab,setTab,spec,setSpec,nodes,students,rows,missing,totalScore,setScores,exams,detail,setDetail,name,setName,description,setDescription,allStudents,setAllStudents,studentIds,setStudentIds,allowRepeat,setAllowRepeat,deadline,setDeadline,confirmed,setConfirmed,busy,loading,error,notice,setNotice,canSave,refresh,run,move,generate,save,open,approve};
}
