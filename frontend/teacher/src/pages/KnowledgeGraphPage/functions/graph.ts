import type {GraphNode} from "../../../../../shared/objects/knowledge/Graph";
export const colors:Record<string,string>={"生物化学":"#93c5fd","细胞生物学":"#86efac","遗传学":"#c4b5fd","植物生理学":"#fdba74","分子生物学":"#67e8f9","生态学":"#fde047","植物学":"#fbbf24","动物学":"#f87171","微生物学":"#fb923c","生理学":"#a78bfa","脊椎动物比较解剖学":"#e879f9"};
export const domainId=(domain:string)=>"domain:"+domain;
/** 广度优先收集子树，适用于任意深度；不向上收集祖先。 */
export function subtree(nodes:GraphNode[],id:string):string[]{
 const children=new Map<string,string[]>();
 for(const n of nodes){const p=n.parentId??domainId(n.domain); children.set(p,[...(children.get(p)??[]),n.id]);}
 const found=new Set<string>();const queue=[id];
 for(let i=0;i<queue.length;i++){const current=queue[i];if(found.has(current))continue;found.add(current);queue.push(...(children.get(current)??[]));}
 return nodes.filter(n=>found.has(n.id)).map(n=>n.id);
}
