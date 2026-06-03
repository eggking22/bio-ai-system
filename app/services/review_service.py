"""审核服务"""
from typing import Optional, List, Dict
from sqlalchemy.orm import Session
from sqlalchemy import and_, or_
from loguru import logger

from app.models.question import Question, ReviewStatus
from app.models.node import Node, QuestionNode
from app.models.review_log import ReviewLog
from app.models.partition import QuestionBankPartition
from app.db.database import SessionLocal
from app.services.classifier_service import get_classifier
from app.utils.json_utils import serialize_json, deserialize_json, normalize_options
from app.utils import enum_or_str


class ReviewService:
    """审核服务"""

    def __init__(self, db: Session):
        self.db = db

    def get_pending_questions(
        self,
        keyword: Optional[str] = None,
        limit: int = 50,
        offset: int = 0
    ) -> tuple[List[Dict], int]:
        """
        获取待审核题目列表

        Args:
            keyword: 搜索关键词
            limit: 每页数量
            offset: 偏移量

        Returns:
            (题目列表, 总数)
        """
        query = self.db.query(Question).filter(
            Question.review_status == 'pending'
        )

        # 搜索
        if keyword:
            query = query.filter(
                or_(
                    Question.content.contains(keyword),
                    Question.explanation.contains(keyword)
                )
            )

        # 总数
        total = query.count()

        # 分页
        questions = query.order_by(Question.created_at.desc()).limit(limit).offset(offset).all()

        # 获取每个题目的节点信息
        result = []
        for q in questions:
            # 获取节点关联
            node_relations = self.db.query(QuestionNode).filter(
                QuestionNode.question_id == q.id
            ).all()

            nodes = []
            for rel in node_relations:
                node = self.db.query(Node).filter(Node.id == rel.node_id).first()
                if node:
                    nodes.append({
                        "node_id": node.id,
                        "name": node.name,
                        "confidence": rel.confidence
                    })

            result.append({
                "id": q.id,
                "content": q.content,
                "answer": q.answer,
                "explanation": q.explanation,
                "options": deserialize_json(q.options),
                "review_status": enum_or_str(q.review_status),
                "source_file": q.source_file,
                "created_at": q.created_at.isoformat() if q.created_at else None,
                "nodes": nodes
            })

        return result, total

    def get_question_detail(self, question_id: int) -> Optional[Dict]:
        """
        获取题目详情

        Args:
            question_id: 题目ID

        Returns:
            题目详情
        """
        question = self.db.query(Question).filter(Question.id == question_id).first()

        if not question:
            return None

        # 获取节点关联
        node_relations = self.db.query(QuestionNode).filter(
            QuestionNode.question_id == question_id
        ).all()

        nodes = []
        for rel in node_relations:
            node = self.db.query(Node).filter(Node.id == rel.node_id).first()
            if node:
                nodes.append({
                    "node_id": node.id,
                    "name": node.name,
                    "level": node.level,
                    "domain": node.domain,
                    "chapter": node.chapter,
                    "section_code": node.section_code,
                    "tags": node.tags or [],
                    "confidence": rel.confidence
                })

        # 获取所有可用节点（用于选择）
        all_nodes = self.db.query(Node).order_by(Node.level, Node.chapter, Node.section_code).all()

        return {
            "id": question.id,
            "content": question.content,
            "options": normalize_options(question.options),
            "answer": question.answer,
            "explanation": question.explanation,
            "quality_level": enum_or_str(question.quality_level),
            "difficulty": enum_or_str(question.difficulty),
            "cognitive_level": enum_or_str(question.cognitive_level) if question.cognitive_level else None,
            "review_status": enum_or_str(question.review_status),
            "source_file": question.source_file,
            "created_at": question.created_at.isoformat() if question.created_at else None,
            "nodes": nodes,
            "all_nodes": [
                {
                    "id": n.id,
                    "name": n.name,
                    "level": n.level,
                    "domain": n.domain,
                    "chapter": n.chapter,
                    "section_code": n.section_code,
                    "tags": n.tags or []
                }
                for n in all_nodes
            ]
        }

    def approve_question(
        self,
        question_id: int,
        partition_id: Optional[int] = None,
        reason: Optional[str] = None,
        reviewer_name: Optional[str] = None
    ) -> bool:
        """
        审核通过

        Args:
            question_id: 题目ID
            partition_id: 归档分区ID
            reason: 审核原因
            reviewer_name: 审核人名称

        Returns:
            是否成功
        """
        question = self.db.query(Question).filter(Question.id == question_id).first()

        if not question:
            logger.error(f"题目不存在: {question_id}")
            return False

        # 记录旧状态
        old_status = enum_or_str(question.review_status)
        old_partition = question.partition_id

        # 更新状态
        question.review_status = "approved"

        # 设置分区
        if partition_id is not None:
            partition = self.db.query(QuestionBankPartition).filter(
                QuestionBankPartition.id == partition_id
            ).first()

            if not partition:
                logger.error(f"分区不存在: {partition_id}")
                return False

            question.partition_id = partition_id

        # 记录审核日志
        log = ReviewLog(
            question_id=question_id,
            reviewer_name=reviewer_name,
            action="approve",
            old_data=serialize_json({"review_status": old_status, "partition_id": old_partition}),
            new_data=serialize_json({"review_status": "approved", "partition_id": partition_id}),
            reason=reason,
            partition_id=partition_id
        )
        self.db.add(log)

        self.db.commit()

        logger.info(f"题目审核通过: id={question_id}, partition_id={partition_id}")
        return True

    def reject_question(
        self,
        question_id: int,
        reason: Optional[str] = None,
        reviewer_name: Optional[str] = None
    ) -> bool:
        """
        审核拒绝

        Args:
            question_id: 题目ID
            reason: 拒绝原因
            reviewer_name: 审核人名称

        Returns:
            是否成功
        """
        question = self.db.query(Question).filter(Question.id == question_id).first()

        if not question:
            logger.error(f"题目不存在: {question_id}")
            return False

        # 记录旧状态
        old_status = enum_or_str(question.review_status)

        # 更新状态
        question.review_status = "rejected"

        # 记录审核日志
        log = ReviewLog(
            question_id=question_id,
            reviewer_name=reviewer_name,
            action="reject",
            old_data=serialize_json({"review_status": old_status}),
            new_data=serialize_json({"review_status": "rejected"}),
            reason=reason
        )
        self.db.add(log)

        self.db.commit()

        logger.info(f"题目审核拒绝: id={question_id}, reason={reason}")
        return True

    def update_question(
        self,
        question_id: int,
        content: Optional[str] = None,
        options: Optional[Dict] = None,
        answer: Optional[str] = None,
        explanation: Optional[str] = None,
        node_ids: Optional[List[str]] = None,
        auto_approve: bool = False,
        reason: Optional[str] = None,
        reviewer_name: Optional[str] = None
    ) -> bool:
        """
        更新题目

        Args:
            question_id: 题目ID
            content: 题干
            options: 选项
            answer: 答案
            explanation: 解析
            node_ids: 节点ID列表
            auto_approve: 是否自动审核通过
            reason: 修改原因
            reviewer_name: 审核人名称

        Returns:
            是否成功
        """
        question = self.db.query(Question).filter(Question.id == question_id).first()

        if not question:
            logger.error(f"题目不存在: {question_id}")
            return False

        # 记录修改前的数据
        old_data = {
            "content": question.content,
            "answer": question.answer,
            "explanation": question.explanation
        }

        # 更新字段
        if content is not None:
            question.content = content
        if options is not None:
            question.options = serialize_json(options)
        if answer is not None:
            question.answer = answer
        if explanation is not None:
            question.explanation = explanation

        # 更新节点关联
        if node_ids is not None:
            # 删除旧的关联
            self.db.query(QuestionNode).filter(
                QuestionNode.question_id == question_id
            ).delete()

            # 创建新的关联
            for node_id in node_ids:
                qn = QuestionNode(
                    question_id=question_id,
                    node_id=node_id,
                    confidence="high"  # 审核员手动指定的，置信度高
                )
                self.db.add(qn)

        # 记录修改后的数据
        new_data = {
            "content": question.content,
            "answer": question.answer,
            "explanation": question.explanation
        }

        # 记录审核日志
        log = ReviewLog(
            question_id=question_id,
            reviewer_name=reviewer_name,
            action="modify",
            old_data=serialize_json(old_data),
            new_data=serialize_json(new_data),
            reason=reason
        )
        self.db.add(log)

        # 自动审核通过
        if auto_approve:
            old_status = enum_or_str(question.review_status)
            question.review_status = "approved"

            # 记录审核通过日志
            approve_log = ReviewLog(
                question_id=question_id,
                reviewer_name=reviewer_name,
                action="approve",
                old_data=serialize_json({"review_status": old_status}),
                new_data=serialize_json({"review_status": "approved"}),
                reason=reason or "自动审核通过"
            )
            self.db.add(approve_log)

        self.db.commit()
        logger.info(f"题目更新成功: id={question_id}, auto_approve={auto_approve}")

        return True

    def reclassify_question(self, question_id: int) -> Optional[Dict]:
        """
        重新分类题目（调用 AI）

        Args:
            question_id: 题目ID

        Returns:
            分类结果
        """
        question = self.db.query(Question).filter(Question.id == question_id).first()

        if not question:
            logger.error(f"题目不存在: {question_id}")
            return None

        # 调用分类服务
        classifier = get_classifier()
        result = classifier.classify(question.content)

        logger.info(f"题目重新分类: id={question_id}, result={result}")

        return result

    def get_review_history(self, question_id: int) -> List[Dict]:
        """
        获取审核历史

        Args:
            question_id: 题目ID

        Returns:
            审核历史列表
        """
        logs = self.db.query(ReviewLog).filter(
            ReviewLog.question_id == question_id
        ).order_by(ReviewLog.created_at.asc()).all()

        result = []
        for log in logs:
            # 获取分区名称（如果有）
            partition_name = None
            if log.partition_id:
                partition = self.db.query(QuestionBankPartition).filter(
                    QuestionBankPartition.id == log.partition_id
                ).first()
                if partition:
                    partition_name = partition.name

            result.append(log.to_dict(partition_name=partition_name))

        return result


def get_review_service(db: Session) -> ReviewService:
    """获取审核服务实例"""
    return ReviewService(db)