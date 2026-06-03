"""审核 API"""
from fastapi import APIRouter, Depends, HTTPException, Request, Form
from fastapi.responses import RedirectResponse
from fastapi.templating import Jinja2Templates
from sqlalchemy.orm import Session
from typing import Optional, List
from loguru import logger
from pydantic import BaseModel

from app.db.database import get_db
from app.models.question import ReviewStatus
from app.services.review_service import get_review_service

router = APIRouter(prefix="/api/v1/review", tags=["人工审核"])

# 模板目录
templates = Jinja2Templates(directory="app/templates")


class ApproveRequest(BaseModel):
    """审核通过请求"""
    question_id: int
    partition_id: Optional[int] = None
    reason: Optional[str] = None


class RejectRequest(BaseModel):
    """审核拒绝请求"""
    question_id: int
    reason: Optional[str] = None


class UpdateRequest(BaseModel):
    """更新题目请求"""
    question_id: int
    content: Optional[str] = None
    options: Optional[dict] = None
    answer: Optional[str] = None
    explanation: Optional[str] = None
    node_ids: Optional[List[str]] = None
    auto_approve: bool = False
    reason: Optional[str] = None


# ==================== 前端页面 ====================

@router.get("/list-page")
async def review_list_page(
    request: Request,
    keyword: Optional[str] = None,
    page: int = 1,
    size: int = 20,
    db: Session = Depends(get_db)
):
    """
    审核列表页面
    """
    service = get_review_service(db)

    questions, total = service.get_pending_questions(
        keyword=keyword,
        limit=size,
        offset=(page - 1) * size
    )

    return templates.TemplateResponse("review_list.html", {
        "request": request,
        "questions": questions,
        "total": total,
        "page": page,
        "size": size,
        "keyword": keyword or ""
    })


@router.get("/detail-page/{question_id}")
async def review_detail_page(
    question_id: int,
    request: Request,
    db: Session = Depends(get_db)
):
    """
    审核详情页面
    """
    service = get_review_service(db)
    detail = service.get_question_detail(question_id)

    if not detail:
        raise HTTPException(status_code=404, detail="题目不存在")

    return templates.TemplateResponse("review_detail.html", {
        "request": request,
        "question": detail
    })


# ==================== API 接口 ====================

@router.get("/list")
async def get_review_list(
    keyword: Optional[str] = None,
    limit: int = 20,
    offset: int = 0,
    db: Session = Depends(get_db)
):
    """
    获取待审核题目列表
    """
    service = get_review_service(db)
    questions, total = service.get_pending_questions(
        keyword=keyword,
        limit=limit,
        offset=offset
    )

    return {
        "total": total,
        "limit": limit,
        "offset": offset,
        "items": questions
    }


@router.get("/{question_id}")
async def get_question_detail(
    question_id: int,
    db: Session = Depends(get_db)
):
    """
    获取题目详情
    """
    service = get_review_service(db)
    detail = service.get_question_detail(question_id)

    if not detail:
        raise HTTPException(status_code=404, detail="题目不存在")

    return detail


@router.post("/approve")
async def approve_question(req: ApproveRequest, db: Session = Depends(get_db)):
    """
    审核通过
    """
    service = get_review_service(db)
    success = service.approve_question(
        question_id=req.question_id,
        partition_id=req.partition_id,
        reason=req.reason
    )

    if not success:
        raise HTTPException(status_code=404, detail="题目不存在")

    return {
        "success": True,
        "message": "审核通过"
    }


@router.post("/reject")
async def reject_question(req: RejectRequest, db: Session = Depends(get_db)):
    """
    审核拒绝
    """
    service = get_review_service(db)
    success = service.reject_question(
        question_id=req.question_id,
        reason=req.reason
    )

    if not success:
        raise HTTPException(status_code=404, detail="题目不存在")

    return {
        "success": True,
        "message": "审核拒绝"
    }


@router.post("/update")
async def update_question(req: UpdateRequest, db: Session = Depends(get_db)):
    """
    更新题目
    """
    service = get_review_service(db)
    success = service.update_question(
        question_id=req.question_id,
        content=req.content,
        options=req.options,
        answer=req.answer,
        explanation=req.explanation,
        node_ids=req.node_ids,
        auto_approve=req.auto_approve,
        reason=req.reason
    )

    if not success:
        raise HTTPException(status_code=404, detail="题目不存在")

    return {
        "success": True,
        "message": "保存成功",
        "auto_approve": req.auto_approve
    }


@router.post("/reclassify/{question_id}")
async def reclassify_question(question_id: int, db: Session = Depends(get_db)):
    """
    重新分类题目（调用 AI）
    """
    service = get_review_service(db)
    result = service.reclassify_question(question_id)

    if not result:
        raise HTTPException(status_code=404, detail="题目不存在")

    return {
        "success": True,
        "result": result
    }


@router.get("/{question_id}/history")
async def get_review_history(
    question_id: int,
    db: Session = Depends(get_db)
):
    """
    获取审核历史
    """
    service = get_review_service(db)
    history = service.get_review_history(question_id)

    return {
        "question_id": question_id,
        "history": history
    }