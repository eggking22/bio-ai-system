"""验证本地教师登录、静态关联和真实模型生成；不调用入库接口。"""
import http.cookiejar
import json
import sqlite3
import sys
import urllib.request
from pathlib import Path
sys.stdout.reconfigure(encoding="utf-8")
root=Path(__file__).resolve().parent.parent
client=urllib.request.build_opener(urllib.request.ProxyHandler({}),urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
base="http://127.0.0.1:8000/api/"
def post(name,body):
    req=urllib.request.Request(base+name,json.dumps(body).encode(),{"Content-Type":"application/json"})
    with client.open(req,timeout=260) as response:
        return json.load(response)
def count():
    with sqlite3.connect("file:"+(root/"data/question-bank.db").as_posix()+"?mode=ro",uri=True) as db:
        return db.execute("SELECT COUNT(*) FROM questions").fetchone()[0]
post("login",{"username":"teacher1","password":"123456"})
try:
    data=post("listgenerationmaterials",{})
    book=next(b for b in data if b["book"]["id"]["value"]=="physiology")
    node="physiology-04-01"
    chunks=[c for c in book["chunks"] if {"value":node} in c["nodeIds"] and len(c["text"])>=100][:3]
    assert chunks,"心脏泵血功能节点未关联可用文段"
    before=count()
    request={"request":{"count":2,"saveToBank":False,"spec":{"difficulty":"easy","cognitiveLevel":"l0","material":{"text":"","mode":"graph","textbookId":book["book"]["id"],"nodeIds":[{"value":node}],"chunkIds":[c["id"] for c in chunks]}}}}
    result=post("generatequestion",request)
    assert len(result["questions"])==2
    for q in result["questions"]:
        assert isinstance(q["content"]["body"]["answer"],bool)
        assert q["content"]["body"]["statement"].strip() and q["content"]["explanation"].strip()
        assert q["textbookChunkIds"]==[c["id"] for c in chunks]
        assert not q.get("savedQuestionId")
    after=count()
    assert before==after,"生成接口意外写入题库"
    report={"nodeId":node,"nodeName":"心脏泵血功能","chunkIds":[c["id"]["value"] for c in chunks],"generated":2,"questionCountBefore":before,"questionCountAfter":after,"questions":result["questions"]}
    (root/".dev").mkdir(exist_ok=True)
    (root/".dev/graph-generation-check.json").write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf-8")
    print(json.dumps(report,ensure_ascii=False))
finally:
    post("logout",{})
