"""审核日志模型"""
from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey
from sqlalchemy.sql import func
from app.db.database import Base


class ReviewLog(Base):
    """审核日志表"""
    __tablename__ = "review_logs"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True, comment="日志ID")
    question_id = Column(Integer, nullable=False, index=True, comment="题目ID")
    reviewer_id = Column(String(100), nullable=True, comment="审核人ID")
    reviewer_name = Column(String(100), nullable=True, comment="审核人名称")
    action = Column(String(20), nullable=False, index=True, comment="操作类型")
    old_data = Column(Text, nullable=True, comment="修改前数据（JSON）")
    new_data = Column(Text, nullable=True, comment="修改后数据（JSON）")
    reason = Column(Text, nullable=True, comment="审核原因/备注")
    partition_id = Column(Integer, ForeignKey("question_bank_partitions.id", ondelete="SET NULL"), nullable=True, comment="归档的分区ID")

    created_at = Column(DateTime(timezone=True), server_default=func.now(), index=True, comment="创建时间")

    def to_dict(self, partition_name=None):
        """转换为字典"""
        return {
            "id": self.id,
            "question_id": self.question_id,
            "reviewer_id": self.reviewer_id,
            "reviewer_name": self.reviewer_name,
            "action": self.action,
            "old_data": self.old_data,
            "new_data": self.new_data,
            "reason": self.reason,
            "partition_id": self.partition_id,
            "partition_name": partition_name,
            "created_at": self.created_at.isoformat() if self.created_at else None,
        }

    def __repr__(self):
        return f"<ReviewLog(id={self.id}, question_id={self.question_id}, action='{self.action}')>"