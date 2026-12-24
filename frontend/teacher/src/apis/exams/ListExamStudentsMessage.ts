import {send} from "../../../../shared/api/send";
import type {StudentProfile} from "../../../../shared/objects/exams/ExamTypes";
export class ListExamStudentsMessage{
 constructor(){}
 send():Promise<StudentProfile[]>{return send("ListExamStudentsMessage",{});}
}
