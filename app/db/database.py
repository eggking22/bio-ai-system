"""数据库连接和会话管理"""
from sqlalchemy import create_engine
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
from app.config import settings
import os

# SQLite 数据库文件路径
DATABASE_DIR = os.path.join(os.path.dirname(__file__), "..", "..", "data")
os.makedirs(DATABASE_DIR, exist_ok=True)
DATABASE_URL = f"sqlite:///{os.path.join(DATABASE_DIR, 'questions.db')}"

# 创建引擎
engine = create_engine(
    DATABASE_URL,
    connect_args={"check_same_thread": False},  # SQLite需要
    echo=settings.app_debug,  # 调试模式下打印SQL
)

# 创建会话工厂
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

# Base类（模型继承）
Base = declarative_base()


def get_db():
    """获取数据库会话（用于FastAPI依赖注入）"""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()


def init_db():
    """初始化数据库，创建所有表"""
    from app.models.question import Question
    from app.models.node import Node, QuestionNode
    from app.models.exam import Exam, ExamQuestion
    from app.models.partition import QuestionBankPartition
    from app.models.review_log import ReviewLog

    Base.metadata.create_all(bind=engine)
    print("✓ 数据库初始化完成")


if __name__ == "__main__":
    init_db()
