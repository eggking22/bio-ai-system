import {send} from "../../../../shared/api/send";
import type {StudentExam} from "../../../../shared/objects/exams/ExamTypes";
export class GetStudentExamMessage{
 constructor(public examId:number){}
 send():Promise<StudentExam>{return send("GetStudentExamMessage",{examId:this.examId});}
}
