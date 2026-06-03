"""题目数据库模型"""
from sqlalchemy import Column, Integer, String, Text, Float, DateTime, Enum, ForeignKey
from sqlalchemy.sql import func
from app.db.database import Base
from app.utils.json_utils import deserialize_json
import enum


class QualityLevel(str, enum.Enum):
    """题目质量等级"""
    REAL_EXAM = "real_exam"  # 真题
    HIGH = "high"  # 高质量
    MEDIUM = "medium"  # 中质量
    LOW = "low"  # 低质量（AI生成的默认为低质量）


class DifficultyLevel(str, enum.Enum):
    """题目难度"""
    EASY = "easy"
    MEDIUM = "medium"
    HARD = "hard"


class QuestionSource(str, enum.Enum):
    """题目来源"""
    REAL_EXAM = "real_exam"  # 真题录入
    AI_GENERATED = "ai_generated"  # AI生成
    MANUAL = "manual"  # 手动录入


class CognitiveLevel(str, enum.Enum):
    """认知层级"""
    L1 = "L1"  # 记忆
    L2 = "L2"  # 理解
    L3 = "L3"  # 应用
    L4 = "L4"  # 分析


class ReviewStatus(str, enum.Enum):
    """审核状态"""
    PENDING = "pending"      # 待审核
    APPROVED = "approved"    # 已审核
    REJECTED = "rejected"    # 已拒绝


class Question(Base):
    """题目表"""
    __tablename__ = "questions"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    content = Column(Text, nullable=False, comment="题目内容")
    options = Column(Text, nullable=True, comment="选项（JSON格式）")
    answer = Column(Text, nullable=False, comment="正确答案")
    explanation = Column(Text, nullable=True, comment="解析")

    # 质量和难度（改为 String 类型）
    quality_level = Column(String(20), nullable=False, default="low", comment="质量等级")
    difficulty = Column(String(20), nullable=False, default="medium", comment="难度等级")
    cognitive_level = Column(String(10), nullable=True, comment="认知层级")

    # 来源信息（改为 String 类型）
    source = Column(String(20), nullable=False, default="ai_generated", comment="题目来源")
    source_metadata = Column(Text, nullable=True, comment="来源元数据（JSON格式，如年份、赛事等）")

    # 审核状态（改为 String 类型）
    review_status = Column(String(20), nullable=False, default="pending", comment="审核状态")
    source_file = Column(String(255), nullable=True, comment="来源文件名（Word导入时记录）")
    partition_id = Column(Integer, ForeignKey("question_bank_partitions.id", ondelete="SET NULL"), nullable=True, comment="题库分区ID")

    # 元数据
    created_at = Column(DateTime(timezone=True), server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime(timezone=True), onupdate=func.now(), comment="更新时间")

    def to_dict(self):
        """转换为字典，自动处理JSON字段"""
        return {
            "id": self.id,
            "content": self.content,
            "options": self.options,
            "answer": self.answer,
            "explanation": self.explanation,
            "quality_level": self.quality_level,
            "difficulty": self.difficulty,
            "cognitive_level": self.cognitive_level,
            "source": self.source,
            "source_metadata": deserialize_json(self.source_metadata),
            "review_status": self.review_status,
            "source_file": self.source_file,
            "partition_id": self.partition_id,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }
