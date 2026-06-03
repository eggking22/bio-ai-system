"""组卷服务：根据参数生成符合要求的试卷"""
from typing import List, Dict, Optional, Tuple
from sqlalchemy.orm import Session
from sqlalchemy import and_, or_, func
from loguru import logger

from app.models.question import Question
from app.models.exam import Exam, ExamQuestion
import random


class ExamGenerator:
    """试卷生成器"""

    def __init__(self, db: Session):
        self.db = db

    def generate_exam(
        self,
        name: str,
        node_ids: List[str],
        node_question_counts: Dict[str, int],
        difficulty: str,
        real_exam_ratio: float,
        total_questions: Optional[int] = None,
        partition_id: Optional[int] = None
    ) -> Tuple[Exam, List[Question]]:
        """
        生成试卷

        Args:
            name: 试卷名称
            node_ids: 选中的知识节点ID列表
            node_question_counts: 各节点题目数量 {node_id: count}
            difficulty: 整体难度 (easy/medium/hard)
            real_exam_ratio: 真题覆盖率 (0.0-1.0)
            total_questions: 总题目数（可选，如果不指定则按node_question_counts计算）
            partition_id: 题库分区ID（可选）

        Returns:
            (Exam对象, 题目列表)
        """
        # 计算总题数
        if total_questions is None:
            total_questions = sum(node_question_counts.values())

        logger.info(f"开始组卷: {name}, 总题数={total_questions}, 真题覆盖率={real_exam_ratio}, 分区={partition_id}")

        # 获取符合条件的题目
        all_questions = self._fetch_questions(
            node_ids=node_ids,
            difficulty=difficulty,
            partition_id=partition_id
        )

        logger.info(f"找到 {len(all_questions)} 道候选题目")

        # 按质量分组
        real_exam_questions = [q for q in all_questions if q.quality_level == "real_exam"]
        high_quality_questions = [q for q in all_questions if q.quality_level == "high"]
        medium_quality_questions = [q for q in all_questions if q.quality_level == "medium"]
        low_quality_questions = [q for q in all_questions if q.quality_level == "low"]

        # 计算各质量等级需要的题目数
        real_exam_target = int(total_questions * real_exam_ratio)
        remaining = total_questions - real_exam_target

        # 优先真题，然后按质量等级降序
        selected_questions = []

        # 1. 选择真题
        selected_questions.extend(self._select_questions(
            real_exam_questions,
            node_ids,
            node_question_counts,
            real_exam_target
        ))

        # 2. 选择高质量题
        if len(selected_questions) < total_questions:
            selected_questions.extend(self._select_questions(
                high_quality_questions,
                node_ids,
                node_question_counts,
                min(len(high_quality_questions), total_questions - len(selected_questions))
            ))

        # 3. 选择中质量题
        if len(selected_questions) < total_questions:
            selected_questions.extend(self._select_questions(
                medium_quality_questions,
                node_ids,
                node_question_counts,
                min(len(medium_quality_questions), total_questions - len(selected_questions))
            ))

        # 4. 如果还不够，选择低质量题（最后手段）
        if len(selected_questions) < total_questions:
            selected_questions.extend(self._select_questions(
                low_quality_questions,
                node_ids,
                node_question_counts,
                min(len(low_quality_questions), total_questions - len(selected_questions))
            ))

        # 如果仍然不够，调整total_questions
        if len(selected_questions) < total_questions:
            logger.warning(f"题目不足: 需要{total_questions}道，实际找到{len(selected_questions)}道")
            total_questions = len(selected_questions)

        # 打乱题目顺序（但尽量保持同类题目集中）
        random.shuffle(selected_questions)

        # 创建试卷记录
        exam = Exam(
            name=name,
            description=f"难度: {difficulty}, 真题覆盖率: {real_exam_ratio}",
            parameters={
                "node_ids": node_ids,
                "node_question_counts": node_question_counts,
                "difficulty": difficulty,
                "real_exam_ratio": real_exam_ratio,
                "target_total": total_questions
            },
            total_questions=len(selected_questions),
            real_exam_count=sum(1 for q in selected_questions if q.quality_level == "real_exam"),
            avg_difficulty=self._calculate_avg_difficulty(selected_questions)
        )

        self.db.add(exam)
        self.db.commit()
        self.db.refresh(exam)

        # 创建试卷-题目关联
        for idx, question in enumerate(selected_questions):
            eq = ExamQuestion(
                exam_id=exam.id,
                question_id=question.id,
                order_number=idx + 1
            )
            self.db.add(eq)

        self.db.commit()

        logger.info(f"组卷完成: {len(selected_questions)}道题, 真题{exam.real_exam_count}道")

        return exam, selected_questions

    def _fetch_questions(
        self,
        node_ids: List[str],
        difficulty: str,
        partition_id: Optional[int] = None
    ) -> List[Question]:
        """
        获取符合条件的题目

        Args:
            node_ids: 节点ID列表
            difficulty: 难度
            partition_id: 分区ID（可选）

        Returns:
            题目列表
        """
        # 查询与指定节点关联的题目
        subquery = self.db.query(QuestionNode.question_id).filter(
            QuestionNode.node_id.in_(node_ids)
        ).subquery()

        query = self.db.query(Question).filter(
            Question.id.in_(subquery),
            Question.review_status == "approved"  # 只获取已审核通过的题目
        )

        # 根据分区筛选
        if partition_id is not None:
            query = query.filter(Question.partition_id == partition_id)

        # 根据难度筛选
        if difficulty == "easy":
            query = query.filter(Question.difficulty.in_(["easy", "medium"]))
        elif difficulty == "medium":
            query = query.filter(Question.difficulty.in_(["easy", "medium", "hard"]))
        elif difficulty == "hard":
            query = query.filter(Question.difficulty.in_(["medium", "hard"]))

        return query.all()

    def _select_questions(
        self,
        questions: List[Question],
        node_ids: List[str],
        node_question_counts: Dict[str, int],
        target_count: int
    ) -> List[Question]:
        """
        从题目列表中选择符合节点分布要求的题目

        Args:
            questions: 候选题目列表
            node_ids: 节点ID列表
            node_question_counts: 各节点需要的题目数
            target_count: 目标题目数

        Returns:
            选中的题目列表
        """
        if not questions:
            return []

        # 获取每个题目关联的节点
        question_ids = [q.id for q in questions]
        node_relations = self.db.query(QuestionNode).filter(
            QuestionNode.question_id.in_(question_ids)
        ).all()

        # 构建题目到节点的映射
        question_to_nodes = {}
        for relation in node_relations:
            if relation.question_id not in question_to_nodes:
                question_to_nodes[relation.question_id] = []
            question_to_nodes[relation.question_id].append(relation.node_id)

        # 为每个题目计算匹配分数（匹配的节点越多、越重要，分数越高）
        scored_questions = []
        for question in questions:
            matched_nodes = set(question_to_nodes.get(question.id, [])) & set(node_ids)
            if matched_nodes:
                # 分数 = 匹配节点数 * 置信度权重
                score = len(matched_nodes)
                scored_questions.append((score, question))

        # 按分数降序排序
        scored_questions.sort(key=lambda x: x[0], reverse=True)

        # 选择题目
        selected = []
        node_remaining = node_question_counts.copy()

        for score, question in scored_questions:
            if len(selected) >= target_count:
                break

            matched_nodes = set(question_to_nodes.get(question.id, [])) & set(node_ids)

            # 检查该题目是否满足某个节点的需求
            for node_id in matched_nodes:
                if node_remaining.get(node_id, 0) > 0:
                    selected.append(question)
                    node_remaining[node_id] -= 1
                    break

        return selected

    def _calculate_avg_difficulty(self, questions: List[Question]) -> float:
        """计算平均难度"""
        if not questions:
            return 0.0

        difficulty_scores = {
            "easy": 1.0,
            "medium": 2.0,
            "hard": 3.0
        }

        total_score = sum(difficulty_scores.get(q.difficulty, 2.0) for q in questions)
        return total_score / len(questions)


def get_exam_generator(db: Session) -> ExamGenerator:
    """获取试卷生成器实例"""
    return ExamGenerator(db)
