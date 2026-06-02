"""审核页面路由（后台管理）"""
from fastapi import APIRouter, Depends, Request
from fastapi.templating import Jinja2Templates
from sqlalchemy.orm import Session

from app.db.database import get_db

router = APIRouter(prefix="/admin", tags=["管理后台"])

templates = Jinja2Templates(directory="app/templates")


@router.get("/import")
async def import_page(request: Request):
    """
    Word 导入页面
    """
    return templates.TemplateResponse("import.html", {"request": request})


@router.get("/review")
async def review_page(request: Request):
    """
    审核列表页面（简化版，直接跳转到 /api/v1/review/list-page）
    """
    from fastapi.responses import RedirectResponse
    return RedirectResponse(url="/api/v1/review/list-page")