from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field
from loguru import logger
from app.agents.question_agent import QuestionAgent

router = APIRouter(prefix="/api/v1/questions", tags=["题目生成"])
_agent = QuestionAgent(auto_check=False)

class GenerateRequest(BaseModel):
    text: str = Field(..., min_length=20, max_length=2000)
    level: str = Field(default="联赛级")

class BatchGenerateRequest(BaseModel):
    texts: list = Field(..., min_length=1, max_length=20)
    level: str = Field(default="联赛级")

@router.post("/generate")
async def generate_question(req: GenerateRequest):
    try:
        result = _agent.run(text=req.text, level=req.level)
        return {"success": True, "data": result}
    except Exception as e:
        logger.error(f"生成失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@router.post("/batch")
async def batch_generate(req: BatchGenerateRequest):
    try:
        results = _agent.run_batch(texts=req.texts, level=req.level)
        return {"success": True, "total": len(results), "data": results}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@router.get("/health")
async def health():
    return {"status": "ok"}