/** 与 Scala Question / ListQuestionsMessage JSON 契约一致。 */
export type Difficulty="easy"|"medium"|"hard";
export type ReviewStatus="pending"|"approved"|"rejected";
export type QuestionSource="manual"|"real_exam"|"ai_generated";
export interface Question {
 id:{value:number};
 content:{body:{statement:string;answer:boolean};explanation:string|null;difficulty:Difficulty;cognitiveLevel:"l0"|"l1"|"l2"|"l3"|"l4"};
 provenance:{source:QuestionSource;sourceFile:string|null;examName:string|null;year:number|null;textbookChunkIds:{value:string}[]};
 quality:"real_exam"|"high"|"medium"|"low";
 reviewStatus:ReviewStatus;
 createdAt:string;updatedAt:string|null;
}
export interface QuestionFilters {difficulty:Difficulty|null;status:ReviewStatus|null;source:QuestionSource|null;search:string}

