import {send} from "../../../../shared/api/send";
import type {ExamSpec,ExamDraftItem,ExamDetail} from "../../../../shared/objects/exams/ExamTypes";
export class SaveExamDraftMessage{
 constructor(public name:string,public description:string|null,public spec:ExamSpec,public items:ExamDraftItem[]){}
 send():Promise<ExamDetail>{return send("SaveExamDraftMessage",{name:this.name,description:this.description,spec:this.spec,items:this.items});}
}
