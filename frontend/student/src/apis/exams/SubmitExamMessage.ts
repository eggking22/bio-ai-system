import {send} from "../../../../shared/api/send";
import type {ExamAnswer,ExamAttempt} from "../../../../shared/objects/exams/ExamTypes";
export class SubmitExamMessage{
 constructor(public examId:number,public submissionKey:string,public answers:ExamAnswer[]){}
 send():Promise<ExamAttempt>{return send("SubmitExamMessage",{examId:this.examId,submissionKey:this.submissionKey,answers:this.answers});}
}
