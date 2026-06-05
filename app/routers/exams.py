"""组卷API"""
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from pydantic import BaseModel, Field, validator
from typing import List, Optional, Dict

from app.db.database import get_db
from app.models.question import Question
from app.models.exam import Exam
from app.services.exam_service import get_exam_generator
from app.utils import enum_or_str
from loguru import logger

router = APIRouter(prefix="/api/v1/exams", tags=["组卷"])


class GenerateExamRequest(BaseModel):
    """组卷请求"""
    name: str = Field(..., min_length=1, max_length=200, description="试卷名称")
    description: Optional[str] = Field(None, description="试卷描述")
    node_ids: List[str] = Field(..., min_length=1, description="选中的知识节点ID列表")
    node_question_counts: Optional[Dict[str, int]] = Field(None, description="各节点题目数量 {node_id: count}")
    difficulty: str = Field("medium", description="整体难度: easy/medium/hard")
    real_exam_ratio: float = Field(0.5, ge=0.0, le=1.0, description="真题覆盖率 (0.0-1.0)")
    total_questions: Optional[int] = Field(None, ge=1, le=200, description="总题目数（可选）")

    @validator("difficulty")
    def validate_difficulty(cls, v):
        if v not in ["easy", "medium", "hard"]:
            raise ValueError("难度必须是 easy/medium/hard")
        return v


class QuestionInExam(BaseModel):
    """试卷中的题目"""
    id: int
    content: str
    options: Optional[str]
    answer: str
    explanation: Optional[str]
    quality_level: str
    difficulty: str
    nodes: List[str] = Field(default_factory=list)


class ExamResponse(BaseModel):
    """试卷响应"""
    id: int
    name: str
    description: Optional[str]
    parameters: Dict
    total_questions: int
    real_exam_count: int
    avg_difficulty: float
    created_at: str
    questions: List[QuestionInExam]


@router.post("/generate", response_model=ExamResponse)
async def generate_exam(req: GenerateExamRequest, db: Session = Depends(get_db)):
    """
    生成试卷

    根据用户选择的节点和参数生成符合要求的试卷
    """
    try:
        # 如果没有指定各节点题目数，则平均分配
        if not req.node_question_counts:
            if req.total_questions:
                count_per_node = req.total_questions // len(req.node_ids)
                req.node_question_counts = {node_id: count_per_node for node_id in req.node_ids}
            else:
                # 默认每个节点2道题
                req.node_question_counts = {node_id: 2 for node_id in req.node_ids}

        generator = get_exam_generator(db)

        exam, questions = generator.generate_exam(
            name=req.name,
            node_ids=req.node_ids,
            node_question_counts=req.node_question_counts,
            difficulty=req.difficulty,
            real_exam_ratio=req.real_exam_ratio,
            total_questions=req.total_questions
        )

        # 获取题目关联的节点
        from app.models.node import QuestionNode
        question_ids = [q.id for q in questions]
        node_relations = db.query(QuestionNode).filter(
            QuestionNode.question_id.in_(question_ids)
        ).all()

        question_to_nodes = {}
        for rel in node_relations:
            if rel.question_id not in question_to_nodes:
                question_to_nodes[rel.question_id] = []
            question_to_nodes[rel.question_id].append(rel.node_id)

        # 构建响应
        exam_response = ExamResponse(
            id=exam.id,
            name=exam.name,
            description=exam.description,
            parameters=exam.parameters,
            total_questions=exam.total_questions,
            real_exam_count=exam.real_exam_count,
            avg_difficulty=exam.avg_difficulty,
            created_at=exam.created_at.isoformat(),
            questions=[
                QuestionInExam(
                    id=q.id,
                    content=q.content,
                    options=q.options,
                    answer=q.answer,
                    explanation=q.explanation,
                    quality_level=enum_or_str(q.quality_level),
                    difficulty=enum_or_str(q.difficulty),
                    nodes=question_to_nodes.get(q.id, [])
                )
                for q in questions
            ]
        )

        logger.info(f"试卷生成成功: id={exam.id}, 题目数={len(questions)}")

        return exam_response

    except Exception as e:
        logger.error(f"组卷失败: {e}")
        db.rollback()
        raise HTTPException(status_code=500, detail=str(e))


@router.get("", response_model=List[ExamResponse])
async def list_exams(
    limit: int = 20,
    offset: int = 0,
    db: Session = Depends(get_db)
):
    """
    获取试卷列表
    """
    exams = db.query(Exam).order_by(Exam.created_at.desc()).limit(limit).offset(offset).all()

    responses = []
    for exam in exams:
        # 获取试卷的题目
        from app.models.exam import ExamQuestion
        from app.models.node import QuestionNode

        exam_questions = db.query(ExamQuestion).filter(
            ExamQuestion.exam_id == exam.id
        ).order_by(ExamQuestion.order_number).all()

        question_ids = [eq.question_id for eq in exam_questions]
        questions = db.query(Question).filter(Question.id.in_(question_ids)).all()

        # 获取题目节点
        node_relations = db.query(QuestionNode).filter(
            QuestionNode.question_id.in_(question_ids)
        ).all()

        question_to_nodes = {}
        for rel in node_relations:
            if rel.question_id not in question_to_nodes:
                question_to_nodes[rel.question_id] = []
            question_to_nodes[rel.question_id].append(rel.node_id)

        responses.append(
            ExamResponse(
                id=exam.id,
                name=exam.name,
                description=exam.description,
                parameters=exam.parameters,
                total_questions=exam.total_questions,
                real_exam_count=exam.real_exam_count,
                avg_difficulty=exam.avg_difficulty,
                created_at=exam.created_at.isoformat(),
                questions=[
                    QuestionInExam(
                        id=q.id,
                        content=q.content,
                        options=q.options,
                        answer=q.answer,
                        explanation=q.explanation,
                        quality_level=enum_or_str(q.quality_level),
                        difficulty=enum_or_str(q.difficulty),
                        nodes=question_to_nodes.get(q.id, [])
                    )
                    for q in questions
                ]
            )
        )

    return responses


@router.get("/from-selected")
async def get_questions_from_selected(
    question_ids: List[int] = Query(..., description="题目ID列表"),
    db: Session = Depends(get_db)
):
    """
    根据已选题目ID获取题目详情

    前端传递格式: question_ids=3&question_ids=15&question_ids=17
    """
    from app.models.node import QuestionNode

    questions = db.query(Question).filter(Question.id.in_(question_ids)).all()

    # 获取题目关联的节点
    node_relations = db.query(QuestionNode).filter(
        QuestionNode.question_id.in_(question_ids)
    ).all()

    question_to_nodes = {}
    for rel in node_relations:
        if rel.question_id not in question_to_nodes:
            question_to_nodes[rel.question_id] = []
        question_to_nodes[rel.question_id].append(rel.node_id)

    return {
        "success": True,
        "total": len(questions),
        "data": [
            {
                "id": q.id,
                "content": q.content,
                "options": q.options,
                "answer": q.answer,
                "explanation": q.explanation,
                "quality_level": enum_or_str(q.quality_level),
                "difficulty": enum_or_str(q.difficulty),
                "nodes": question_to_nodes.get(q.id, [])
            }
            for q in questions
        ]
    }


@router.get("/{exam_id}", response_model=ExamResponse)
async def get_exam(exam_id: int, db: Session = Depends(get_db)):
    """
    获取单个试卷详情
    """
    exam = db.query(Exam).filter(Exam.id == exam_id).first()

    if not exam:
        raise HTTPException(status_code=404, detail=f"试卷 {exam_id} 不存在")

    # 获取试卷的题目
    from app.models.exam import ExamQuestion
    from app.models.node import QuestionNode

    exam_questions = db.query(ExamQuestion).filter(
        ExamQuestion.exam_id == exam.id
    ).order_by(ExamQuestion.order_number).all()

    question_ids = [eq.question_id for eq in exam_questions]
    questions = db.query(Question).filter(Question.id.in_(question_ids)).all()

    # 获取题目节点
    node_relations = db.query(QuestionNode).filter(
        QuestionNode.question_id.in_(question_ids)
    ).all()

    question_to_nodes = {}
    for rel in node_relations:
        if rel.question_id not in question_to_nodes:
            question_to_nodes[rel.question_id] = []
        question_to_nodes[rel.question_id].append(rel.node_id)

    return ExamResponse(
        id=exam.id,
        name=exam.name,
        description=exam.description,
        parameters=exam.parameters,
        total_questions=exam.total_questions,
        real_exam_count=exam.real_exam_count,
        avg_difficulty=exam.avg_difficulty,
        created_at=exam.created_at.isoformat(),
        questions=[
            QuestionInExam(
                id=q.id,
                content=q.content,
                options=q.options,
                answer=q.answer,
                explanation=q.explanation,
                quality_level=enum_or_str(q.quality_level),
                difficulty=enum_or_str(q.difficulty),
                nodes=question_to_nodes.get(q.id, [])
            )
            for q in questions
        ]
    )


@router.delete("/{exam_id}")
async def delete_exam(exam_id: int, db: Session = Depends(get_db)):
    """
    删除试卷
    """
    exam = db.query(Exam).filter(Exam.id == exam_id).first()

    if not exam:
        raise HTTPException(status_code=404, detail=f"试卷 {exam_id} 不存在")

    # 删除试卷-题目关联
    from app.models.exam import ExamQuestion
    db.query(ExamQuestion).filter(ExamQuestion.exam_id == exam_id).delete()

    # 删除试卷
    db.delete(exam)
    db.commit()

    return {"message": f"试卷 {exam_id} 已删除"}


@router.get("/health")
async def health():
    """健康检查"""
    return {"status": "ok", "service": "exams"}
