"""试卷相关模型"""
from sqlalchemy import Column, Integer, String, Text, JSON, DateTime, Float
from sqlalchemy.sql import func
from app.db.database import Base


class Exam(Base):
    """试卷表"""
    __tablename__ = "exams"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    name = Column(String(200), nullable=False, comment="试卷名称")
    description = Column(Text, nullable=True, comment="试卷描述")

    # 组卷参数
    parameters = Column(JSON, nullable=False, comment="组卷参数（JSON格式）")

    # 统计信息
    total_questions = Column(Integer, nullable=False, default=0, comment="题目总数")
    real_exam_count = Column(Integer, nullable=False, default=0, comment="真题数量")
    avg_difficulty = Column(Float, nullable=True, comment="平均难度")

    created_at = Column(DateTime(timezone=True), server_default=func.now(), comment="创建时间")

    def to_dict(self):
        return {
            "id": self.id,
            "name": self.name,
            "description": self.description,
            "parameters": self.parameters,
            "total_questions": self.total_questions,
            "real_exam_count": self.real_exam_count,
            "avg_difficulty": self.avg_difficulty,
            "created_at": self.created_at.isoformat() if self.created_at else None,
        }


class ExamQuestion(Base):
    """试卷-题目关联表"""
    __tablename__ = "exam_questions"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    exam_id = Column(Integer, nullable=False, index=True, comment="试卷ID")
    question_id = Column(Integer, nullable=False, index=True, comment="题目ID")
    order_number = Column(Integer, nullable=False, comment="题目顺序")
    score = Column(Float, nullable=True, comment="题目分值")

    created_at = Column(DateTime(timezone=True), server_default=func.now())

    def to_dict(self):
        return {
            "id": self.id,
            "exam_id": self.exam_id,
            "question_id": self.question_id,
            "order_number": self.order_number,
            "score": self.score,
            "created_at": self.created_at.isoformat() if self.created_at else None,
        }
