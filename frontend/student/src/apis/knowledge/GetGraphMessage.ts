import {send} from "../../../../shared/api/send";
import type {GraphResponse} from "../../../../shared/objects/knowledge/Graph";
export class GetGraphMessage {send(signal?:AbortSignal):Promise<GraphResponse>{return send("GetGraphMessage",{},signal);}}
