import {send} from "../../../../shared/api/send";
import type {Exam} from "../../../../shared/objects/exams/ExamTypes";
export class PublishExamMessage{
 constructor(public examId:number,public allStudents:boolean,public studentIds:number[],public allowRepeat:boolean,public deadline:string|null){}
 send():Promise<Exam>{return send("PublishExamMessage",{examId:this.examId,allStudents:this.allStudents,studentIds:this.studentIds,allowRepeat:this.allowRepeat,deadline:this.deadline});}
}
