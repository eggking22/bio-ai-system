"""本地计算适配器：正文由 Scala 从数据库传入；文件仅提供原向量索引。"""
import sys,json,hashlib,logging
from pathlib import Path
import numpy as np
import jieba
from rank_bm25 import BM25Okapi
jieba.setLogLevel(logging.ERROR)
def tokenize(text):
    return [t.lower() for t in jieba.lcut(text) if any(c.isalnum() for c in t)]
def main():
    req=json.load(sys.stdin)
    chunks=req["chunks"]; query=req["query"]; mode=req["mode"]; k=req["topK"]
    index=Path(sys.argv[1])
    manifest=json.loads((index/"manifest.json").read_text(encoding="utf-8"))
    if manifest["embedder"]!="hash": raise ValueError("当前仅支持原 hash 索引")
    ids=json.loads((index/"embeddings.ids.json").read_text(encoding="utf-8"))
    by_id={c["id"]["value"]:c for c in chunks}
    if any(i not in by_id for i in ids): raise ValueError("索引与数据库 chunk 不一致")
    dense=[]; sparse=[]
    if mode in ("hybrid","dense"):
        matrix=np.load(index/"embeddings.npy",allow_pickle=False)
        if matrix.shape!=(len(ids),manifest["embedding_dim"]): raise ValueError("向量维度不一致")
        seed=int.from_bytes(hashlib.sha256(query.encode("utf-8")).digest()[:8],"little")
        vector=np.random.default_rng(seed).standard_normal(matrix.shape[1])
        vector=vector/np.linalg.norm(vector)
        scores=matrix @ (vector/np.linalg.norm(vector))
        dense=[(ids[i],float(scores[i])) for i in np.argsort(-scores,kind="stable")[:max(20,k)]]
    if mode in ("hybrid","sparse"):
        scores=BM25Okapi([tokenize(by_id[i]["text"]) for i in ids]).get_scores(tokenize(query))
        sparse=[(ids[i],float(scores[i])) for i in np.argsort(-scores,kind="stable")[:max(20,k)] if scores[i]>0]
    if mode=="hybrid":
        scores={}
        for leg in (dense,sparse):
            for rank,(i,_) in enumerate(leg,1): scores[i]=scores.get(i,0)+1/(60+rank)
        ranked=sorted(scores.items(),key=lambda x:(-x[1],x[0]))[:k]
    else: ranked=(dense if mode=="dense" else sparse)[:k]
    d=dict(dense);s=dict(sparse)
    json.dump([dict(chunk=by_id[i],score=score,rank=rank,denseScore=d.get(i),sparseScore=s.get(i),fusionScore=score if mode=="hybrid" else None) for rank,(i,score) in enumerate(ranked,1)],sys.stdout,ensure_ascii=False)
if __name__=="__main__": main()
