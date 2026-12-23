import SubjectNodePicker,{type KnowledgeNode} from "./components/SubjectNodePicker";
import {useEffect,useState} from "react";
import {send} from "../../../../shared/api/send";
import Navigation from "../../../../shared/components/ui/Navigation";
import QuestionGenerationPage,{type Material} from "../QuestionGenerationPage";
type Id={value:string};
type Chunk={id:Id;textbookId:Id;text:string;breadcrumb:string[];pages:number[];nodeIds:Id[]};
type Book={book:{id:Id;title:string};chunks:Chunk[]};
type Node=KnowledgeNode;
type Mode="section"|"retrieval"|"graph";
const titles={section:"教材章节出题",retrieval:"检索选段出题",graph:"知识图谱出题"};
const field="rounded-lg border border-slate-200 p-2";
/** 三个独立路由共用素材列表和生成预览，各入口保持独立选择状态。 */
export default function GenerationSources({mode}:{mode:Mode}){
 const [books,setBooks]=useState<Book[]>([]),[book,setBook]=useState("");
 const [nodes,setNodes]=useState<Node[]>([]),[nodeIds,setNodesSelected]=useState<string[]>([]);
 const [chapter,setChapter]=useState(""),[query,setQuery]=useState(""),[hits,setHits]=useState<string[]>([]);
 const [selected,setSelected]=useState<string[]>([]),[error,setError]=useState(""),[notice,setNotice]=useState(""),[busy,setBusy]=useState(false),[loaded,setLoaded]=useState(false);
 const [material,setMaterial]=useState<Material>();
 useEffect(()=>{Promise.all([send<Book[]>("ListGenerationMaterialsMessage",{}),send<{nodes:Node[]}>("GetGraphMessage",{})]).then(([b,g])=>{setBooks(b);setBook(b[0]?.book.id.value??"");setNodes(g.nodes);setLoaded(true);}).catch(e=>setError(e.message));},[]);
 const current=books.find(b=>b.book.id.value===book);
 const chapters=[...new Set(current?.chunks.flatMap(ch=>ch.breadcrumb)??[])];
 const chunks=current?.chunks.filter(ch=>mode==="section"?!!chapter&&ch.breadcrumb.includes(chapter):mode==="retrieval"?hits.includes(ch.id.value):ch.nodeIds.some(n=>nodeIds.includes(n.value)))??[];
 const chosen=current?.chunks.filter(ch=>selected.includes(ch.id.value))??[];
 const chars=chosen.map(ch=>ch.text).join("\n\n").length;
 const nodeChunkCounts:Record<string,number>={};
 for(const chunk of current?.chunks??[])for(const node of chunk.nodeIds)nodeChunkCounts[node.value]=(nodeChunkCounts[node.value]??0)+1;
 const overLimit=selected.length>100||chars>30000;
 const allSelected=chunks.length>0&&chunks.every(ch=>selected.includes(ch.id.value));
 function selectWithinLimit(){
  const ids:string[]=[];let size=0;
  for(const chunk of chunks){const next=size+chunk.text.length+(ids.length?2:0);if(ids.length>=100||next>30000)break;ids.push(chunk.id.value);size=next;}
  setSelected(ids);setNotice(`已按教材顺序选取前 ${ids.length} 个片段，共 ${size} 字；其余片段未选中。`);
 }
 function useSelected(){
  if(material&&!window.confirm("更新素材将清空下方生成预览，是否继续？"))return;
  setMaterial({text:"",mode,textbookId:{value:book},chunkIds:selected.map(value=>({value})),nodeIds:mode==="graph"?nodeIds.map(value=>({value})):[]});
  requestAnimationFrame(()=>document.getElementById("generation-preview")?.scrollIntoView({behavior:"smooth",block:"start"}));
 }
 function toggle(id:string){setSelected(s=>s.includes(id)?s.filter(x=>x!==id):[...s,id]);}
 async function search(){setBusy(true);setError("");try{const r=await send<{hits:{chunk:Chunk}[]}>("SearchTextbookMessage",{query,textbookId:{value:book},mode:"sparse",topK:30});setHits(r.hits.map(h=>h.chunk.id.value));setSelected([]);}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
 async function classify(){setBusy(true);setError("");try{const result=await send<{added:number}>("ClassifyChunkNodesMessage",{textbookId:{value:book},chunkIds:selected.map(value=>({value}))});setBooks(await send<Book[]>("ListGenerationMaterialsMessage",{}));setNotice(`新增 ${result.added} 条关联（按章节标题匹配节点全名）。可继续人工修正。`);}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
 async function saveLinks(){setBusy(true);setError("");try{await send("SaveChunkNodesMessage",{textbookId:{value:book},chunkIds:selected.map(value=>({value})),nodeIds:nodeIds.map(value=>({value}))});setBooks(bs=>bs.map(b=>b.book.id.value!==book?b:{...b,chunks:b.chunks.map(ch=>selected.includes(ch.id.value)?{...ch,nodeIds:nodeIds.map(value=>({value}))}:ch)}));setNotice("片段的知识节点关联已保存，可在知识图谱出题入口使用。");}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
 return <main className="min-h-screen bg-[#f4f6fb] text-slate-800"><Navigation/><div className="mx-auto max-w-5xl space-y-5 px-5 py-8">
 <h1 className="text-2xl font-semibold">{titles[mode]}</h1>
 <div className="flex flex-wrap gap-4">{Object.entries(titles).map(([key,label])=><a className="text-blue-700 underline" key={key} href={"/teacher/"+({section:"textbook",retrieval:"chunk",graph:"graph"}[key])+"-generation"}>{label}</a>)}</div>
 {!loaded&&!error&&<p role="status">正在加载教材…</p>}
 <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-5">
 <label>教材 <select className={field} value={book} onChange={e=>{setBook(e.target.value);setChapter("");setSelected([]);setHits([]);}}>{books.map(b=><option key={b.book.id.value} value={b.book.id.value}>{b.book.title}</option>)}</select></label>
 {mode==="section"&&<label className="block">章节 <input className={field} list="chapters" value={chapter} onChange={e=>{setChapter(e.target.value);setSelected([]);}} placeholder="输入或选择教材章节"/><datalist id="chapters">{chapters.map(c=><option key={c} value={c}/>)}</datalist></label>}
 {mode==="retrieval"&&<form className="flex gap-3" onSubmit={e=>{e.preventDefault();void search();}}><input required className={field+" flex-1"} value={query} onChange={e=>setQuery(e.target.value)} placeholder="输入教材关键词"/><button disabled={busy||!book} className="text-blue-700">检索文段</button></form>}
 <details open={mode==="graph"}><summary className="cursor-pointer text-blue-700">{mode==="graph"?"选择知识节点（直接关联的教材片段）":"维护所选片段的知识节点分类"}</summary>
 <p className="my-2 text-sm text-slate-500">{mode==="graph"?"按学科展开并勾选节点；下方展示当前教材直接绑定的片段，可批量选择出题。":"可多选；保存分类会替换所选片段的原关联。清空后保存可取消关联。"}</p>
 <SubjectNodePicker nodes={nodes} selected={nodeIds} counts={nodeChunkCounts} onChange={ids=>{setNodesSelected(ids);if(mode==="graph")setSelected([]);}}/>
 {mode!=="graph"&&<button disabled={busy||selected.length===0||selected.length>100} className="mr-5 mt-3 text-blue-700 disabled:opacity-40" onClick={()=>void classify()}>按章节标题识别关联</button>}
 {mode!=="graph"&&<button disabled={busy||selected.length===0||selected.length>100} className="mt-3 text-blue-700 disabled:opacity-40" onClick={()=>void saveLinks()}>保存所选片段分类</button>}</details>
 </section>
 {error&&<p role="alert" className="text-red-600">{error}</p>}{notice&&<p role="status" className="text-emerald-700">{notice}</p>}
 <section className="space-y-3 rounded-xl border border-slate-200 bg-white p-4" aria-label="批量选择教材片段">
 <div className="flex flex-wrap items-center justify-between gap-3"><h2 className="font-semibold">匹配片段 <span className="text-slate-500">{chunks.length}</span></h2><p aria-live="polite" className={"text-sm "+(overLimit?"text-red-600":"text-slate-500")}>已选 {selected.length} 个 · {chars} 字</p></div>
 <div className="flex flex-wrap items-center gap-3"><label className="flex items-center gap-2 text-sm"><input type="checkbox" disabled={!chunks.length||busy} checked={allSelected} ref={el=>{if(el)el.indeterminate=selected.length>0&&!allSelected;}} onChange={e=>setSelected(e.target.checked?chunks.map(ch=>ch.id.value):[])}/>全选匹配片段</label>
 <button type="button" disabled={!chunks.length||busy} className="rounded-lg border border-blue-200 px-3 py-2 text-sm text-blue-700 disabled:opacity-40" onClick={selectWithinLimit}>按出题上限选取</button>
 <button type="button" disabled={!selected.length||busy} className="text-sm text-slate-500 disabled:opacity-40" onClick={()=>setSelected([])}>清空片段</button>
 <button type="button" disabled={busy||!selected.length||overLimit} className="ml-auto rounded-lg bg-blue-600 px-4 py-2 text-sm text-white disabled:opacity-40" onClick={useSelected}>用选中 {selected.length} 个片段出题</button></div>
 <p className="text-xs text-slate-500">每批最多 100 个片段、30000 字。“按出题上限选取”按教材顺序选择一批，之后仍可逐个调整。</p>
 {overLimit&&<p role="alert" className="text-sm text-red-600">当前选择超出单次出题上限，请减少片段，或点击“按出题上限选取”。</p>}
 </section>
 {loaded&&chunks.length===0&&<p className="text-slate-500">{mode==="graph"?"暂无关联片段，请先在教材章节或检索选段入口保存片段分类。":"请选择章节或检索关键词。"}</p>}
 <div className="max-h-[36rem] space-y-3 overflow-auto">{chunks.map(ch=><article key={ch.id.value} className="rounded-xl border bg-white p-4"><label className="flex gap-3 text-blue-700"><input type="checkbox" checked={selected.includes(ch.id.value)} onChange={()=>toggle(ch.id.value)}/>{ch.breadcrumb.join(" › ")||"未分节"} · 页 {ch.pages.join("、")}</label><p className="mt-2 whitespace-pre-wrap text-sm leading-7">{ch.text}</p><p className="text-xs text-slate-500">关联节点：{ch.nodeIds.map(id=>nodes.find(n=>n.id===id.value)?.name??id.value).join("、")||"未分类"}</p></article>)}</div>
 </div>{material&&<div id="generation-preview"><QuestionGenerationPage key={JSON.stringify(material)} embedded title={titles[mode]+" · 生成预览"} material={material}/></div>}</main>;
}
