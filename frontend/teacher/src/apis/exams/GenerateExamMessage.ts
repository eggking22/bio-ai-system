import {send} from "../../../../shared/api/send";
import type {ExamSpec,ExamPreview} from "../../../../shared/objects/exams/ExamTypes";
export class GenerateExamMessage{
 constructor(public spec:ExamSpec){}
 send():Promise<ExamPreview>{return send("GenerateExamMessage",{spec:this.spec});}
}
