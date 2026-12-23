export function deriveApiName(messageName:string):string {return messageName.replace(/Message$/, "").toLowerCase();}
