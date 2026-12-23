import {useEffect,useState} from "react";
import {send} from "../../../../shared/api/send";
import Navigation from "../../../../shared/components/ui/Navigation";
import QuestionGenerationPage,{type Material} from "../QuestionGenerationPage";
type Id={value:string};
type Chunk={id:Id;textbookId:Id;text:string;breadcrumb:string[];pages:number[];nodeIds:Id[]};
type Book={book:{id:Id;title:string};chunks:Chunk[]};
type Node={id:string;name:string;parentId:string|null};
type Mode="section"|"retrieval"|"graph";
const titles={section:"教材章节出题",retrieval:"检索选段出题",graph:"知识图谱出题"};
const field="rounded-lg border border-slate-200 p-2";
/** 三个独立路由共用素材列表和生成预览，各入口保持独立选择状态。 */
export default function GenerationSources({mode}:{mode:Mode}){
 const [books,setBooks]=useState<Book[]>([]),[book,setBook]=useState("");
 const [nodes,setNodes]=useState<Node[]>([]),[nodeIds,setNodesSelected]=useState<string[]>([]);
 const [nodeQuery,setNodeQuery]=useState("");
 const [chapter,setChapter]=useState(""),[query,setQuery]=useState(""),[hits,setHits]=useState<string[]>([]);
 const [selected,setSelected]=useState<string[]>([]),[error,setError]=useState(""),[notice,setNotice]=useState(""),[busy,setBusy]=useState(false),[loaded,setLoaded]=useState(false);
 const [material,setMaterial]=useState<Material>();
 useEffect(()=>{Promise.all([send<Book[]>("ListGenerationMaterialsMessage",{}),send<{nodes:Node[]}>("GetGraphMessage",{})]).then(([b,g])=>{setBooks(b);setBook(b[0]?.book.id.value??"");setNodes(g.nodes);setLoaded(true);}).catch(e=>setError(e.message));},[]);
 const current=books.find(b=>b.book.id.value===book);
 const chapters=[...new Set(current?.chunks.flatMap(ch=>ch.breadcrumb)??[])];
 const chunks=current?.chunks.filter(ch=>mode==="section"?!!chapter&&ch.breadcrumb.includes(chapter):mode==="retrieval"?hits.includes(ch.id.value):ch.nodeIds.some(n=>nodeIds.includes(n.value)))??[];
 const chosen=current?.chunks.filter(ch=>selected.includes(ch.id.value))??[];
 const chars=chosen.reduce((sum,ch)=>sum+ch.text.length+2,0);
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
 <p className="my-2 text-sm text-slate-500">可多选；保存分类会替换所选片段的原关联。清空后保存可取消关联。</p>
 <input aria-label="筛选知识节点" className={field+" mb-3 w-full"} placeholder="筛选节点名称" value={nodeQuery} onChange={e=>setNodeQuery(e.target.value)}/><div className="max-h-60 overflow-auto rounded border p-3">{nodes.filter(n=>n.name.includes(nodeQuery)).map(n=><label className="mr-4 inline-flex gap-2 py-1 text-sm" key={n.id}><input type="checkbox" checked={nodeIds.includes(n.id)} onChange={e=>{setNodesSelected(s=>e.target.checked?[...s,n.id]:s.filter(id=>id!==n.id));if(mode==="graph")setSelected([]);}}/>{n.name}</label>)}</div>
 {mode!=="graph"&&<button disabled={busy||selected.length===0||selected.length>100} className="mr-5 mt-3 text-blue-700 disabled:opacity-40" onClick={()=>void classify()}>按章节标题识别关联</button>}
 {mode!=="graph"&&<button disabled={busy||selected.length===0||selected.length>100} className="mt-3 text-blue-700 disabled:opacity-40" onClick={()=>void saveLinks()}>保存所选片段分类</button>}</details>
 </section>
 {error&&<p role="alert" className="text-red-600">{error}</p>}{notice&&<p role="status" className="text-emerald-700">{notice}</p>}
 <p>匹配 {chunks.length} 个片段 · 已选 {selected.length} 个 · 约 {chars} 字（最多 30000 字）</p>
 {loaded&&chunks.length===0&&<p className="text-slate-500">{mode==="graph"?"暂无关联片段，请先在教材章节或检索选段入口保存片段分类。":"请选择章节或检索关键词。"}</p>}
 <div className="max-h-[36rem] space-y-3 overflow-auto">{chunks.map(ch=><article key={ch.id.value} className="rounded-xl border bg-white p-4"><label className="flex gap-3 text-blue-700"><input type="checkbox" checked={selected.includes(ch.id.value)} onChange={()=>toggle(ch.id.value)}/>{ch.breadcrumb.join(" › ")||"未分节"} · 页 {ch.pages.join("、")}</label><p className="mt-2 whitespace-pre-wrap text-sm leading-7">{ch.text}</p><p className="text-xs text-slate-500">关联节点：{ch.nodeIds.map(id=>nodes.find(n=>n.id===id.value)?.name??id.value).join("、")||"未分类"}</p></article>)}</div>
 <button className="rounded-lg bg-blue-600 px-4 py-2 text-white disabled:opacity-40" disabled={busy||selected.length===0||selected.length>100||chars>30000} onClick={()=>{if(material&&!window.confirm("更新素材将清空下方生成预览，是否继续？"))return;setMaterial({text:"",mode,textbookId:{value:book},chunkIds:selected.map(value=>({value})),nodeIds:mode==="graph"?nodeIds.map(value=>({value})):[]});}}>使用所选素材配置出题</button>
 </div>{material&&<QuestionGenerationPage key={JSON.stringify(material)} embedded title={titles[mode]+" · 生成预览"} material={material}/>}</main>;
}
