import {useEffect,useState} from "react";
import {GetGraphMessage} from "../../apis/knowledge/GetGraphMessage";
import Navigation from "../../../../shared/components/ui/Navigation";
import {send} from "../../../../shared/api/send";

type Draft={content:{body:{statement:string;answer:boolean};explanation:string|null;difficulty:string;cognitiveLevel:string};suggestedNodeIds:{value:string}[]};
type Row={key:string;draft:Draft;nodeOptions:{value:string}[];savedId?:number};
export type Material={text:string;nodeIds:{value:string}[];chunkIds:{value:string}[];textbookId?:{value:string};mode:string};
type Operation="generate"|"regenerate"|"save"|null;
const levels={easy:"简单",medium:"中等",hard:"困难"};
const cognitiveLevels={l0:"未分类",l1:"记忆",l2:"理解",l3:"应用",l4:"分析"};
const button="rounded-lg bg-blue-600 px-4 py-2 text-white disabled:opacity-40";
const newRow=(draft:Draft):Row=>({key:crypto.randomUUID(),draft,nodeOptions:draft.suggestedNodeIds});

export default function QuestionGenerationPage({material,title="AI 判断题生成",embedded=false}:{material?:Material;title?:string;embedded?:boolean}){
 const [nodeNames,setNodeNames]=useState<Record<string,string>>({});
 const [nodeNamesError,setNodeNamesError]=useState("");
 useEffect(()=>{
  const controller=new AbortController();
  new GetGraphMessage().send(controller.signal)
   .then(graph=>setNodeNames(Object.fromEntries(graph.nodes.map(node=>[node.id,node.name]))))
   .catch(e=>{if(e.name!=="AbortError")setNodeNamesError("节点名称暂时加载失败，当前显示节点 ID。");});
  return ()=>controller.abort();
 },[]);
 const [text,setText]=useState(""),[count,setCount]=useState(5);
 const [difficulty,setDifficulty]=useState("easy"),[cognitiveLevel,setCognitive]=useState("l0");
 const [rows,setRows]=useState<Row[]>([]),[selected,setSelected]=useState<Set<string>>(new Set());
 const [operation,setOperation]=useState<Operation>(null),[error,setError]=useState(""),[notice,setNotice]=useState("");
 const busy=operation!==null;
 const available=rows.filter(row=>row.savedId===undefined);
 const chosen=available.filter(row=>selected.has(row.key));
 const allSelected=available.length>0&&chosen.length===available.length;

 function toggle(key:string){
  setSelected(previous=>{const next=new Set(previous);next.has(key)?next.delete(key):next.add(key);return next;});
 }
 function edit(key:string,update:(draft:Draft)=>Draft){
  setRows(previous=>previous.map(row=>row.key===key?{...row,draft:update(row.draft)}:row));
 }
 async function generateQuestions(amount:number){
  if(!material&&(!text.trim()||text.length>30000))throw new Error("请输入 1–30000 字的命题素材。");
  if(!Number.isInteger(amount)||amount<1||amount>30)throw new Error("题目数量须为 1–30 的整数。");
  const result=await send<{questions:Draft[]}>("GenerateQuestionMessage",{
   request:{count:amount,spec:{material:material??{text,nodeIds:[],mode:"pasted_text",chunkIds:[]},difficulty,cognitiveLevel},saveToBank:false}
  });
  if(result.questions.length!==amount)throw new Error("返回题数不符合要求，原预览已保留，请重试。");
  return result.questions;
 }
 async function generateAll(){
  if(available.length>0&&!window.confirm("重新生成将替换当前未入库的预览，是否继续？"))return;
  setOperation("generate");setError("");setNotice("");
  try{
   const drafts=await generateQuestions(count);
   setRows(previous=>[...previous.filter(row=>row.savedId!==undefined),...drafts.map(newRow)]);
   setSelected(new Set());setNotice("生成完成。请勾选需要入库或重新生成的题目。");
  }catch(e){setError((e as Error).message);}finally{setOperation(null);}
 }
 async function regenerateSelected(){
  if(chosen.length===0)return;
  const keys=new Set(chosen.map(row=>row.key));
  setOperation("regenerate");setError("");setNotice("");
  try{
   const drafts=await generateQuestions(chosen.length);
   let index=0;
   setRows(previous=>previous.map(row=>keys.has(row.key)?newRow(drafts[index++]):row));
   setSelected(new Set());setNotice(`已重新生成 ${drafts.length} 题，其余题目保持不变。请重新审核并勾选新题。`);
  }catch(e){setError((e as Error).message);}finally{setOperation(null);}
 }
 async function saveSelected(){
  if(chosen.length===0)return;
  const keys=chosen.map(row=>row.key);
  setOperation("save");setError("");setNotice("");
  try{
   const result=await send<{ids:number[]}>("SaveGeneratedQuestionsMessage",{questions:chosen.map(row=>row.draft)});
   const saved=new Map(keys.map((key,i)=>[key,result.ids[i]]));
   setRows(previous=>previous.map(row=>saved.has(row.key)?{...row,savedId:saved.get(row.key)}:row));
   setSelected(new Set());setNotice(`已将 ${keys.length} 题保存为待审核题目。未选中的题目仍保留在预览中。`);
  }catch(e){setError((e as Error).message);}finally{setOperation(null);}
 }
 return <main className="min-h-screen bg-[#f4f6fb] text-slate-800">{!embedded&&<Navigation/>}
 <div className="mx-auto max-w-5xl px-5 py-8">
 <h1 className="text-2xl font-semibold">{title}</h1>
 <p className="mb-6 mt-2 text-sm text-slate-500">生成结果默认不入库。勾选部分题目后，可保存为待审核题目或重新生成。</p>
 <form className="rounded-xl border border-slate-200 bg-white p-5" onSubmit={e=>{e.preventDefault();void generateAll();}}>
 <fieldset disabled={busy} className="space-y-4">
 {!material&&<label className="block text-sm">命题素材<textarea required maxLength={30000} rows={9} value={text} onChange={e=>setText(e.target.value)} className="mt-2 w-full rounded-lg border border-slate-200 p-3"/></label>}
 <div className="flex flex-wrap items-end gap-4">
 <label>数量<input required type="number" min={1} max={30} step={1} value={count} onChange={e=>setCount(Number(e.target.value))} className="ml-2 w-20 rounded border border-slate-200 p-2"/></label>
 <label>难度<select value={difficulty} onChange={e=>setDifficulty(e.target.value)} className="ml-2 rounded border border-slate-200 p-2">{Object.entries(levels).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label>
 <label>认知层级<select value={cognitiveLevel} onChange={e=>setCognitive(e.target.value)} className="ml-2 rounded border border-slate-200 p-2">{Object.entries(cognitiveLevels).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label></div>
 <button className={button} disabled={busy}>{operation==="generate"?"正在生成…":available.length>0?"重新生成全部未入库题目":"生成判断题"}</button>
 </fieldset></form>
 {error&&<p role="alert" className="mt-4 text-red-600">{error}</p>}
 {notice&&<p role="status" className="mt-4 text-emerald-700">{notice}</p>}
 {nodeNamesError&&<p role="status" className="mt-4 text-sm text-amber-700">{nodeNamesError}</p>}
 {rows.length>0&&<section className="mt-7">
 <h2 className="mb-4 text-lg font-semibold">生成结果（{rows.length}）</h2>
 <div className="mb-4 flex flex-wrap items-center gap-3 rounded-xl border border-slate-200 bg-white p-4">
 <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={allSelected} disabled={busy||available.length===0} onChange={()=>setSelected(allSelected?new Set():new Set(available.map(row=>row.key)))}/>全选未入库题目</label>
 <span className="text-sm text-slate-500">已选 {chosen.length} / {available.length} 题</span>
 <button type="button" className={button} disabled={busy||chosen.length===0} onClick={()=>void saveSelected()}>{operation==="save"?"正在入库…":`入库选中题目（${chosen.length}）`}</button>
 <button type="button" className="rounded-lg border border-blue-200 px-4 py-2 text-blue-700 disabled:opacity-40" disabled={busy||chosen.length===0} onClick={()=>void regenerateSelected()}>{operation==="regenerate"?"正在重新生成…":`重新生成选中题目（${chosen.length}）`}</button>
 <p className="w-full text-xs text-slate-500">重新生成使用上方当前素材、难度和认知层级，题数按勾选数量计算；未选中题目保持不变。已入库题目只读。</p>
 </div>
 {rows.map((row,i)=>{const q=row.draft;const saved=row.savedId!==undefined;return <article key={row.key} className={"mb-4 rounded-xl border bg-white p-5 "+(selected.has(row.key)?"border-blue-400":"border-slate-200")}>
 <div className="flex flex-wrap items-center justify-between gap-2">
 <label className="flex items-center gap-2 text-sm"><input type="checkbox" aria-label={`选择第 ${i+1} 题`} disabled={busy||saved} checked={!saved&&selected.has(row.key)} onChange={()=>toggle(row.key)}/>第 {i+1} 题</label>
 <span className="text-xs text-slate-500">{levels[q.content.difficulty as keyof typeof levels]} · {cognitiveLevels[q.content.cognitiveLevel as keyof typeof cognitiveLevels]}</span>
 {saved&&<span className="rounded bg-emerald-50 px-2 py-1 text-xs text-emerald-700">已入库 · 待审核</span>}
 </div>
 <fieldset disabled={busy||saved}>
 <textarea aria-label={`题目 ${i+1}`} value={q.content.body.statement} onChange={e=>edit(row.key,x=>({...x,content:{...x.content,body:{...x.content.body,statement:e.target.value}}}))} className="mt-3 w-full rounded border border-slate-200 p-3 disabled:bg-slate-50"/>
 <label className="mt-3 flex items-center gap-2 text-sm">标准答案<select value={String(q.content.body.answer)} onChange={e=>edit(row.key,x=>({...x,content:{...x.content,body:{...x.content.body,answer:e.target.value==="true"}}}))} className="rounded border border-slate-200 p-2"><option value="true">正确</option><option value="false">错误</option></select></label>
 <div className="mt-4 rounded-lg bg-slate-50 p-3"><p className="mb-2 text-sm font-medium">自动识别的知识节点（默认勾选，可取消）</p>{row.nodeOptions.length===0?<p className="text-xs text-slate-500">未识别到明确关联节点</p>:row.nodeOptions.map(node=><label key={node.value} className="mr-4 inline-flex items-center gap-2 text-sm"><input type="checkbox" checked={q.suggestedNodeIds.some(n=>n.value===node.value)} onChange={e=>edit(row.key,x=>({...x,suggestedNodeIds:e.target.checked?[...x.suggestedNodeIds,node]:x.suggestedNodeIds.filter(n=>n.value!==node.value)}))}/><span title={node.value}>{nodeNames[node.value]??node.value}</span></label>)}</div>
 <textarea aria-label={`解析 ${i+1}`} value={q.content.explanation??""} onChange={e=>edit(row.key,x=>({...x,content:{...x.content,explanation:e.target.value}}))} className="mt-3 w-full rounded border border-slate-200 p-3 disabled:bg-slate-50"/>
 </fieldset></article>;})}
 </section>}
 </div></main>;
}
