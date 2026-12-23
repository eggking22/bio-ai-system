import {useEffect,useRef} from "react";
import * as d3 from "d3";
import type {GraphNode,GraphLink} from "../../../../../shared/objects/knowledge/Graph";
import {colors,domainId} from "../functions/graph";
type VisualNode=GraphNode & d3.SimulationNodeDatum;
export default function GraphCanvas({nodes,links,expanded,selected,onSelect,onToggle}:{nodes:GraphNode[];links:GraphLink[];expanded:Set<string>;selected:string|null;onSelect:(n:GraphNode)=>void;onToggle:(id:string)=>void}){
 const ref=useRef<SVGSVGElement>(null);
 const actions=useRef({onSelect,onToggle});actions.current={onSelect,onToggle};
 const transform=useRef(d3.zoomIdentity);
 useEffect(()=>{
  const element=ref.current!;const width=element.clientWidth||1000,height=element.clientHeight||700;
  const svg=d3.select(element);svg.selectAll("*").remove();
  const group=svg.append("g");
  const domains=[...new Set(nodes.map(n=>n.domain))].map((name)=>({id:domainId(name),name,domain:name,depth:0,parentId:null,sectionCode:"",importance:5,tags:[]}));
  const visible=new Set(domains.map(n=>n.id));
  // 只有已展开且可见的父节点允许子节点出现。
  for(const n of [...nodes].sort((a,b)=>a.depth-b.depth)){const p=n.parentId??domainId(n.domain);if(visible.has(p)&&expanded.has(p))visible.add(n.id);}
  const data:VisualNode[]=[...domains,...nodes.filter(n=>visible.has(n.id))].map((n,i)=>({...n,x:width/2+Math.cos(i*2.4)*180,y:height/2+Math.sin(i*2.4)*180}));
  const edges=[...nodes.filter(n=>visible.has(n.id)).map(n=>({source:n.parentId??domainId(n.domain),target:n.id,relationType:"belongs_to"})),...links.filter(l=>visible.has(l.source)&&visible.has(l.target))];
  const line=group.append("g").selectAll("line").data(edges).join("line").attr("stroke",d=>d.relationType==="prerequisite"?"#fbbf24":"#cbd5e1").attr("stroke-opacity",0.55).attr("stroke-dasharray",d=>d.relationType==="related"?"4 4":"").attr("stroke-width",1.4);
  const circles=group.append("g").selectAll<SVGGElement,VisualNode>("g").data(data).join("g").attr("cursor","pointer").attr("tabindex",0).attr("role","button").attr("aria-label",d=>d.name).attr("data-node-id",d=>d.id);
  circles.append("circle").attr("r",d=>d.depth===0?36:Math.max(10,27-d.depth*4)).attr("fill",d=>colors[d.domain]??"#93c5fd").attr("stroke",d=>d.id===selected?"#2563eb":"#fff").attr("stroke-width",d=>d.id===selected?4:2);
  circles.append("text").attr("text-anchor","middle").attr("y",d=>d.depth===0?54:Math.max(10,27-d.depth*4)+17).attr("fill","#334155").attr("font-size",d=>d.depth===0?14:11).attr("font-weight",d=>d.depth===0?600:400).text(d=>d.name.length>18?d.name.slice(0,17)+"…":d.name);
  circles.append("title").text(d=>d.name+" · 双击展开/收起，单击查看题目");
  let clickTimer:ReturnType<typeof setTimeout>|undefined;
  circles.on("click",(event,d)=>{event.stopPropagation();clearTimeout(clickTimer);clickTimer=setTimeout(()=>actions.current.onSelect(d),240);})
   .on("dblclick",(event,d)=>{event.stopPropagation();clearTimeout(clickTimer);actions.current.onToggle(d.id);})
   .on("keydown",(event,d)=>{if(event.key==="Enter")actions.current.onSelect(d);if(event.key===" "){event.preventDefault();actions.current.onToggle(d.id);}});
  const simulation=d3.forceSimulation(data).force("link",d3.forceLink<VisualNode,any>(edges).id(d=>d.id).distance(100).strength(.5))
    .force("charge",d3.forceManyBody().strength(-200)).force("center",d3.forceCenter(width/2,height/2))
    .force("x",d3.forceX<VisualNode>(width/2).strength(.09))
    .force("y",d3.forceY<VisualNode>(height/2).strength(.12))
    .force("collide",d3.forceCollide<VisualNode>().radius(d=>d.depth===0?66:43));
  circles.call(d3.drag<SVGGElement,VisualNode>().on("start",(e,d)=>{if(!e.active)simulation.alphaTarget(.3).restart();d.fx=d.x;d.fy=d.y;}).on("drag",(e,d)=>{d.fx=e.x;d.fy=e.y;}).on("end",(e,d)=>{if(!e.active)simulation.alphaTarget(0);d.fx=null;d.fy=null;}));
  simulation.on("tick",()=>{line.attr("x1",d=>(d.source as unknown as VisualNode).x!).attr("y1",d=>(d.source as unknown as VisualNode).y!).attr("x2",d=>(d.target as unknown as VisualNode).x!).attr("y2",d=>(d.target as unknown as VisualNode).y!);circles.attr("transform",d=>"translate("+d.x+","+d.y+")");});
  const zoom=d3.zoom<SVGSVGElement,unknown>().scaleExtent([.15,4]).on("zoom",event=>{transform.current=event.transform;group.attr("transform",event.transform);});
  svg.call(zoom).on("dblclick.zoom",null).call(zoom.transform,transform.current);
  return ()=>{clearTimeout(clickTimer);simulation.stop();svg.on(".zoom",null);};
 },[nodes,links,expanded,selected]);
 return <svg ref={ref} className="h-full w-full" aria-label="可交互知识图谱"/>;
}
