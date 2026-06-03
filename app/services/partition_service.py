"""题库分区服务"""
from typing import List, Optional, Dict
from sqlalchemy.orm import Session
from sqlalchemy import func, and_, or_
from loguru import logger

from app.models.partition import QuestionBankPartition
from app.models.question import Question
from app.db.database import SessionLocal
from app.utils import enum_or_str


class PartitionService:
    """题库分区服务"""

    def __init__(self, db: Session):
        self.db = db

    def get_all_partitions(self, enabled_only: bool = True) -> List[QuestionBankPartition]:
        """
        获取所有分区

        Args:
            enabled_only: 是否只返回启用的分区

        Returns:
            分区列表
        """
        query = self.db.query(QuestionBankPartition)

        if enabled_only:
            query = query.filter(QuestionBankPartition.enabled == True)

        return query.order_by(QuestionBankPartition.sort_order).all()

    def get_partition_by_id(self, partition_id: int) -> Optional[QuestionBankPartition]:
        """
        根据 ID 获取分区

        Args:
            partition_id: 分区 ID

        Returns:
            分区对象
        """
        return self.db.query(QuestionBankPartition).filter(
            QuestionBankPartition.id == partition_id
        ).first()

    def create_partition(
        self,
        name: str,
        description: Optional[str] = None,
        sort_order: int = 0,
        enabled: bool = True
    ) -> QuestionBankPartition:
        """
        创建分区

        Args:
            name: 分区名称
            description: 描述
            sort_order: 排序
            enabled: 是否启用

        Returns:
            创建的分区对象
        """
        # 检查名称是否重复
        existing = self.db.query(QuestionBankPartition).filter(
            QuestionBankPartition.name == name
        ).first()

        if existing:
            raise ValueError(f"分区名称 '{name}' 已存在")

        partition = QuestionBankPartition(
            name=name,
            description=description,
            sort_order=sort_order,
            enabled=enabled
        )

        self.db.add(partition)
        self.db.commit()
        self.db.refresh(partition)

        logger.info(f"创建分区成功: id={partition.id}, name={name}")
        return partition

    def update_partition(
        self,
        partition_id: int,
        name: Optional[str] = None,
        description: Optional[str] = None,
        sort_order: Optional[int] = None,
        enabled: Optional[bool] = None
    ) -> bool:
        """
        更新分区

        Args:
            partition_id: 分区 ID
            name: 分区名称
            description: 描述
            sort_order: 排序
            enabled: 是否启用

        Returns:
            是否成功
        """
        partition = self.db.query(QuestionBankPartition).filter(
            QuestionBankPartition.id == partition_id
        ).first()

        if not partition:
            logger.error(f"分区不存在: {partition_id}")
            return False

        # 检查名称是否重复
        if name and name != partition.name:
            existing = self.db.query(QuestionBankPartition).filter(
                and_(
                    QuestionBankPartition.name == name,
                    QuestionBankPartition.id != partition_id
                )
            ).first()

            if existing:
                raise ValueError(f"分区名称 '{name}' 已存在")

        if name is not None:
            partition.name = name
        if description is not None:
            partition.description = description
        if sort_order is not None:
            partition.sort_order = sort_order
        if enabled is not None:
            partition.enabled = enabled

        self.db.commit()
        logger.info(f"更新分区成功: id={partition_id}")

        return True

    def delete_partition(self, partition_id: int) -> bool:
        """
        删除分区

        Args:
            partition_id: 分区 ID

        Returns:
            是否成功
        """
        partition = self.db.query(QuestionBankPartition).filter(
            QuestionBankPartition.id == partition_id
        ).first()

        if not partition:
            logger.error(f"分区不存在: {partition_id}")
            return False

        # 检查是否有题目关联
        question_count = self.db.query(Question).filter(
            Question.partition_id == partition_id
        ).count()

        if question_count > 0:
            # 将关联题目的 partition_id 设为 NULL
            self.db.query(Question).filter(
                Question.partition_id == partition_id
            ).update({"partition_id": None})

        self.db.delete(partition)
        self.db.commit()

        logger.info(f"删除分区成功: id={partition_id}, 关联题目={question_count}")
        return True

    def get_partition_stats(self, partition_id: int) -> Optional[Dict]:
        """
        获取分区统计信息

        Args:
            partition_id: 分区 ID

        Returns:
            统计信息
        """
        partition = self.get_partition_by_id(partition_id)

        if not partition:
            return None

        # 题目总数
        total_questions = self.db.query(Question).filter(
            and_(
                Question.partition_id == partition_id,
                Question.review_status == "approved"
            )
        ).count()

        # 审核状态分布
        status_distribution = self.db.query(
            Question.review_status,
            func.count(Question.id)
        ).filter(
            Question.partition_id == partition_id
        ).group_by(Question.review_status).all()

        status_dict = {enum_or_str(status): count for status, count in status_distribution}

        # 难度分布
        difficulty_distribution = self.db.query(
            Question.difficulty,
            func.count(Question.id)
        ).filter(
            and_(
                Question.partition_id == partition_id,
                Question.review_status == "approved"
            )
        ).group_by(Question.difficulty).all()

        difficulty_dict = {enum_or_str(difficulty): count for difficulty, count in difficulty_distribution}

        return {
            "partition_id": partition.id,
            "partition_name": partition.name,
            "total_questions": total_questions,
            "status_distribution": status_dict,
            "difficulty_distribution": difficulty_dict
        }


def get_partition_service(db: Session) -> PartitionService:
    """获取分区服务实例"""
    return PartitionService(db)