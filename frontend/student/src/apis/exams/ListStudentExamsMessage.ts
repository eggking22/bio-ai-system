import {send} from "../../../../shared/api/send";
import type {StudentExam} from "../../../../shared/objects/exams/ExamTypes";
export class ListStudentExamsMessage{
 constructor(){}
 send():Promise<StudentExam[]>{return send("ListStudentExamsMessage",{});}
}
