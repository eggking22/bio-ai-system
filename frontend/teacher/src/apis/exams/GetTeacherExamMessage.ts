import {send} from "../../../../shared/api/send";
import type {ExamDetail} from "../../../../shared/objects/exams/ExamTypes";
export class GetTeacherExamMessage{
 constructor(public examId:number){}
 send():Promise<ExamDetail>{return send("GetTeacherExamMessage",{examId:this.examId});}
}
