import {send} from "../../../../shared/api/send";
import type {Content,BankQuestion} from "../../../../shared/objects/exams/ExamTypes";
export class ReviewQuestionMessage{
 constructor(public questionId:{value:number},public action:"approve"|"reject",public expectedContent:Content,public reason:string|null=null){}
 send():Promise<BankQuestion>{return send("ReviewQuestionMessage",{questionId:this.questionId,action:this.action,expectedContent:this.expectedContent,reason:this.reason});}
}
