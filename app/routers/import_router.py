"""题目录入和管理API"""
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from pydantic import BaseModel, Field, validator
from typing import List, Optional, Dict
from datetime import datetime

from app.db.database import get_db
from app.models.question import Question, QualityLevel, QuestionSource, DifficultyLevel, ReviewStatus
from app.models.node import QuestionNode
from app.services.classifier_service import get_classifier
from app.utils.json_utils import serialize_json, deserialize_json
from loguru import logger

router = APIRouter(prefix="/api/v1/import", tags=["题目录入"])


class QuestionImportRequest(BaseModel):
    """单题导入请求"""
    content: str = Field(..., min_length=10, max_length=2000, description="题目内容")
    options: Optional[str] = Field(None, description="选项（JSON格式）")
    answer: str = Field(..., min_length=1, description="正确答案")
    explanation: Optional[str] = Field(None, description="解析")
    quality_level: Optional[QualityLevel] = Field(None, description="质量等级（不填则自动分类）")
    difficulty: Optional[DifficultyLevel] = Field(None, description="难度（不填则自动分类）")
    source: Optional[QuestionSource] = Field(None, description="来源（默认为manual）")
    source_metadata: Optional[Dict] = Field(None, description="来源元数据")
    node_ids: Optional[List[str]] = Field(None, description="节点ID列表（不填则自动分类）")
    confidence: Optional[str] = Field(None, description="分类置信度（不填则自动分类）")


class BatchImportRequest(BaseModel):
    """批量导入请求"""
    questions: List[QuestionImportRequest] = Field(..., min_length=1, max_length=50, description="题目列表")


class QuestionResponse(BaseModel):
    """题目响应"""
    id: int
    content: str
    options: Optional[str]
    answer: str
    explanation: Optional[str]
    quality_level: str
    difficulty: str
    cognitive_level: Optional[str] = Field(None, description="认知层级")
    source: str
    source_metadata: Optional[Dict]
    created_at: str
    nodes: List[Dict] = Field(default_factory=list)


@router.post("/question", response_model=QuestionResponse, status_code=status.HTTP_201_CREATED)
async def import_question(
    req: QuestionImportRequest,
    db: Session = Depends(get_db),
    auto_classify: bool = True
):
    """
    导入单道题目

    如果未提供quality_level、difficulty、node_ids，则自动调用LLM进行分类
    """
    try:
        # 自动分类
        if auto_classify and (not req.quality_level or not req.difficulty or not req.node_ids):
            classifier = get_classifier()
            result = classifier.classify(req.content)

            logger.info(f"自动分类结果: {result}")

            # 填充缺失字段
            if not req.quality_level:
                req.quality_level = QualityLevel.LOW  # 默认为低质量

            if not req.difficulty:
                difficulty_map = {"easy": "easy", "medium": "medium", "hard": "hard"}
                req.difficulty = DifficultyLevel(result.get("difficulty", "medium"))

            if not req.node_ids:
                req.node_ids = result.get("node_ids", [])

            confidence = result.get("confidence", "low")
        else:
            confidence = "high"  # 手动指定视为高置信度

        # 创建题目记录
        # 手动录入的题目默认审核通过
        question = Question(
            content=req.content,
            options=req.options,
            answer=req.answer,
            explanation=req.explanation,
            quality_level=req.quality_level or QualityLevel.LOW,
            difficulty=req.difficulty or DifficultyLevel.MEDIUM,
            source=req.source or QuestionSource.MANUAL,
            source_metadata=serialize_json(req.source_metadata),
            review_status=ReviewStatus.APPROVED  # 手动录入默认已审核
        )

        db.add(question)
        db.commit()
        db.refresh(question)

        # 创建题目-节点关联
        nodes_data = []
        if req.node_ids:
            for node_id in req.node_ids:
                qn = QuestionNode(
                    question_id=question.id,
                    node_id=node_id,
                    confidence=confidence
                )
                db.add(qn)
                nodes_data.append({
                    "node_id": node_id,
                    "confidence": confidence
                })

        db.commit()

        logger.info(f"题目导入成功: id={question.id}, 节点数={len(req.node_ids or [])}")

        # 获取 cognitive_level（可能为None）
        cognitive_level = None
        if question.cognitive_level:
            cognitive_level = question.cognitive_level.value

        return QuestionResponse(
            id=question.id,
            content=question.content,
            options=question.options,
            answer=question.answer,
            explanation=question.explanation,
            quality_level=question.quality_level.value,
            difficulty=question.difficulty.value,
            cognitive_level=cognitive_level,
            source=question.source.value,
            source_metadata=deserialize_json(question.source_metadata),
            created_at=question.created_at.isoformat(),
            nodes=nodes_data
        )

    except Exception as e:
        logger.error(f"题目录入失败: {e}")
        db.rollback()
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/batch", response_model=List[QuestionResponse])
async def batch_import_questions(
    req: BatchImportRequest,
    db: Session = Depends(get_db),
    auto_classify: bool = True
):
    """批量导入题目"""
    results = []

    for question_req in req.questions:
        try:
            result = await import_question(question_req, db, auto_classify)
            results.append(result)
        except Exception as e:
            logger.error(f"批量导入失败（跳过）: {e}")
            # 继续处理其他题目
            continue

    return results


@router.get("/health")
async def health():
    """健康检查"""
    return {"status": "ok", "service": "question-import"}
