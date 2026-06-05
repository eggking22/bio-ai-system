from fastapi import APIRouter, HTTPException, Query, Depends
from pydantic import BaseModel, Field
from loguru import logger
from sqlalchemy.orm import Session
from typing import Optional

from app.agents.question_agent import QuestionAgent
from app.db.database import get_db
from app.models.question import Question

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

@router.get("/all")
async def get_all_questions(
    limit: int = Query(20, ge=1, le=100, description="返回数量限制"),
    db: Session = Depends(get_db)
):
    """
    获取题目列表

    返回题目数据，支持分页限制
    """
    try:
        query = db.query(Question)
        total = query.count()
        questions = query.order_by(Question.id.desc()).limit(limit).all()

        return {
            "success": True,
            "total": total,
            "data": [q.to_dict() for q in questions]
        }
    except Exception as e:
        logger.error(f"获取题目列表失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@router.get("/health")
async def health():
    return {"status": "ok"}