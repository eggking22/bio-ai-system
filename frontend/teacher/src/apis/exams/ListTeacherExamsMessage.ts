import {send} from "../../../../shared/api/send";
import type {Exam} from "../../../../shared/objects/exams/ExamTypes";
export class ListTeacherExamsMessage{
 constructor(){}
 send():Promise<Exam[]>{return send("ListTeacherExamsMessage",{});}
}
