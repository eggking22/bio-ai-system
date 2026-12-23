// 对齐后端 services.knowledge.objects.apiTypes；图谱 DTO 使用裸字符串 ID。
export interface GraphNode { id:string; name:string; domain:string; depth:number; parentId:string|null; sectionCode:string; importance:number; tags:string[] }
export interface GraphLink { source:string; target:string; relationType:string }
export interface GraphResponse {nodes:GraphNode[]; links:GraphLink[]}
export interface GraphQuestion {id:number; statement:string; difficulty:string; reviewStatus:string; nodeIds:string[]}
export interface NodeQuestionsResponse {questions:GraphQuestion[]}
