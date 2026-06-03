"""题库分区模型"""
from sqlalchemy import Column, Integer, String, Text, Boolean, DateTime
from sqlalchemy.sql import func
from app.db.database import Base


class QuestionBankPartition(Base):
    """题库分区表"""
    __tablename__ = "question_bank_partitions"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True, comment="分区ID")
    name = Column(String(100), nullable=False, unique=True, comment="分区名称")
    description = Column(Text, nullable=True, comment="描述")
    sort_order = Column(Integer, nullable=False, default=0, comment="排序")
    enabled = Column(Boolean, nullable=False, default=True, comment="是否启用")

    created_at = Column(DateTime(timezone=True), server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime(timezone=True), onupdate=func.now(), comment="更新时间")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "name": self.name,
            "description": self.description,
            "sort_order": self.sort_order,
            "enabled": self.enabled,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }

    def __repr__(self):
        return f"<QuestionBankPartition(id={self.id}, name='{self.name}')>"