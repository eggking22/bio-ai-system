import {send} from "../../../../shared/api/send";
import type {Question,QuestionFilters} from "../../../../shared/objects/questions/Question";
export class ListQuestionsMessage {
 constructor(readonly filters:QuestionFilters){}
 send(signal?:AbortSignal):Promise<{questions:Question[]}> {
  return send("ListQuestionsMessage",this.filters,signal);
 }
}

