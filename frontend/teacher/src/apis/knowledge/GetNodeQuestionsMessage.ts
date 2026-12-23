import {send} from "../../../../shared/api/send";
import type {NodeQuestionsResponse} from "../../../../shared/objects/knowledge/Graph";
export class GetNodeQuestionsMessage {
 constructor(readonly nodeIds:string[]){}
 send(signal?:AbortSignal):Promise<NodeQuestionsResponse>{return send("GetNodeQuestionsMessage",{nodeIds:this.nodeIds},signal);}
}
