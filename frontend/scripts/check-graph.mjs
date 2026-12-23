import fs from "node:fs";
import ts from "typescript";
import assert from "node:assert/strict";
const source = fs.readFileSync(new URL("../teacher/src/pages/KnowledgeGraphPage/functions/graph.ts", import.meta.url), "utf8");
const js = ts.transpileModule(source,{compilerOptions:{module:ts.ModuleKind.ESNext}}).outputText;
const {subtree,domainId} = await import("data:text/javascript;base64,"+Buffer.from(js).toString("base64"));
const nodes = [
 {id:"2.2",parentId:null,domain:"生物化学"},
 {id:"2.2.1",parentId:"2.2",domain:"生物化学"},
 {id:"2.2.1.1",parentId:"2.2.1",domain:"生物化学"},
 {id:"2.2.1.1.1",parentId:"2.2.1.1",domain:"生物化学"},
 {id:"other",parentId:null,domain:"遗传学"},
];
assert.deepEqual(subtree(nodes,"2.2"),["2.2","2.2.1","2.2.1.1","2.2.1.1.1"]);
assert.ok(!subtree(nodes,"2.2.1.1").includes("2.2.1"));
assert.deepEqual(subtree(nodes,domainId("生物化学")),["2.2","2.2.1","2.2.1.1","2.2.1.1.1"]);
console.log("PASS: arbitrary depth, ancestor visibility, no downward inheritance, domain boundary");

