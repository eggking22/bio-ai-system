import {send} from "../../../../shared/api/send";
import type {Exam} from "../../../../shared/objects/exams/ExamTypes";
export class WithdrawExamMessage{
 constructor(public examId:number){}
 send():Promise<Exam>{return send("WithdrawExamMessage",{examId:this.examId});}
}
