from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.templating import Jinja2Templates
from fastapi.staticfiles import StaticFiles
from loguru import logger
import sys

# from app.routers import questions
# from app.routers import import_router
# from app.routers import nodes
# from app.routers import exams
from app.routers.questions import router as questions_router
from app.routers.import_router import router as import_router
from app.routers.nodes import router as nodes_router
from app.routers.exams import router as exams_router
from app.routers.word_import import router as word_import_router
from app.routers.review import router as review_router
from app.routers.admin import router as admin_router
from app.routers.partition import router as partition_router
from app.routers.graph import router as graph_router
from app.db.database import init_db

logger.remove()
logger.add(sys.stdout, format="<green>{time:HH:mm:ss}</green> | <level>{level: <8}</level> | {message}", level="DEBUG")
logger.add("logs/app.log", rotation="10 MB", level="INFO")

app = FastAPI(title="生物竞赛AI教辅系统", version="0.2.0")

app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])

# 挂载静态文件目录
app.mount("/static", StaticFiles(directory="app/static"), name="static")

# 注册路由器
# app.include_router(questions.router)
# app.include_router(import_router.router)
# app.include_router(nodes.router)
# app.include_router(exams.router)
app.include_router(questions_router)
app.include_router(import_router)
app.include_router(nodes_router)
app.include_router(exams_router)
app.include_router(word_import_router)
app.include_router(review_router)
app.include_router(admin_router)
app.include_router(partition_router)
app.include_router(graph_router)

@app.get("/")
async def root():
    return {
        "project": "生物竞赛AI教辅系统",
        "version": "0.2.0",
        "docs": "/docs",
        "endpoints": {
            "questions": "/api/v1/questions",
            "import": "/api/v1/import",
            "nodes": "/api/v1/nodes",
            "exams": "/api/v1/exams"
        }
    }

@app.on_event("startup")
async def startup():
    """启动时初始化数据库"""
    logger.info("正在初始化数据库...")
    init_db()
    logger.info("服务启动成功 ✓")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
