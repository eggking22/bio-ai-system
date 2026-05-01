"""知识节点模型（用于SQLite中的节点缓存）"""
from sqlalchemy import Column, Integer, String, Text, JSON, DateTime
from sqlalchemy.sql import func
from app.db.database import Base


class Node(Base):
    """知识节点表（Neo4j节点的镜像，用于快速查询）"""
    __tablename__ = "nodes"

    id = Column(String(100), primary_key=True, index=True, comment="节点ID（如 biochem-02）")
    name = Column(String(200), nullable=False, comment="节点名称")
    level = Column(Integer, nullable=False, comment="层级（1=章，2=节，3=小节）")
    domain = Column(String(100), nullable=False, comment="领域（如 生物化学）")
    chapter = Column(Integer, nullable=False, comment="章号")
    section_code = Column(String(20), nullable=False, comment="节编号（如 2.1）")
    importance = Column(Integer, nullable=False, comment="重要性（1-5）")
    tags = Column(JSON, nullable=True, comment="标签列表")
    prerequisites = Column(JSON, nullable=True, comment="前置节点ID列表")
    related = Column(JSON, nullable=True, comment="相关节点ID列表")

    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), onupdate=func.now())

    def to_dict(self):
        return {
            "id": self.id,
            "name": self.name,
            "level": self.level,
            "domain": self.domain,
            "chapter": self.chapter,
            "section_code": self.section_code,
            "importance": self.importance,
            "tags": self.tags or [],
            "prerequisites": self.prerequisites or [],
            "related": self.related or [],
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }


class QuestionNode(Base):
    """题目-节点关联表"""
    __tablename__ = "question_nodes"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    question_id = Column(Integer, nullable=False, index=True, comment="题目ID")
    node_id = Column(String(100), nullable=False, index=True, comment="节点ID")
    confidence = Column(String(20), nullable=False, comment="置信度：high/medium/low")

    created_at = Column(DateTime(timezone=True), server_default=func.now())

    def to_dict(self):
        return {
            "id": self.id,
            "question_id": self.question_id,
            "node_id": self.node_id,
            "confidence": self.confidence,
            "created_at": self.created_at.isoformat() if self.created_at else None,
        }
