"""导入示例题目数据（用于快速测试）"""
import sys
from pathlib import Path

# 添加项目根目录到Python路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from sqlalchemy.orm import Session
from app.db.database import SessionLocal, init_db
from app.models.question import Question, QualityLevel, DifficultyLevel, QuestionSource
from app.models.node import QuestionNode
from app.utils.json_utils import serialize_json
from loguru import logger


SAMPLE_QUESTIONS = [
    # 真题
    {
        "content": "2020年全国中学生生物学联赛第5题：下列关于DNA结构的描述，错误的是：\nA. DNA是双链结构\nB. 碱基配对遵循A-T、G-C原则\nC. 两条链平行反向\nD. 磷酸基团位于螺旋内侧",
        "options": "A. DNA是双链结构\nB. 碱基配对遵循A-T、G-C原则\nC. 两条链平行反向\nD. 磷酸基团位于螺旋内侧",
        "answer": "D",
        "explanation": "DNA双螺旋结构中，磷酸基团和脱氧核糖构成骨架，位于螺旋外侧；碱基位于螺旋内侧，通过氢键配对。",
        "quality_level": QualityLevel.REAL_EXAM,
        "difficulty": DifficultyLevel.MEDIUM,
        "source": QuestionSource.REAL_EXAM,
        "source_metadata": {"year": 2020, "exam_type": "全国联赛", "question_no": 5},
        "node_ids": ["biochem-03-04"],
        "confidence": "high"
    },
    {
        "content": "2021年全国中学生生物学联赛第8题：下列关于蛋白质变性的说法，正确的是：\nA. 变性后肽键断裂\nB. 变性是不可逆过程\nC. 变性后失去生物活性\nD. 变性只影响一级结构",
        "options": "A. 变性后肽键断裂\nB. 变性是不可逆过程\nC. 变性后失去生物活性\nD. 变性只影响一级结构",
        "answer": "C",
        "explanation": "蛋白质变性是指空间结构破坏，但一级结构（肽键）不改变。变性后通常失去生物活性，但变性不一定是不可逆的。",
        "quality_level": QualityLevel.REAL_EXAM,
        "difficulty": DifficultyLevel.MEDIUM,
        "source": QuestionSource.REAL_EXAM,
        "source_metadata": {"year": 2021, "exam_type": "全国联赛", "question_no": 8},
        "node_ids": ["biochem-02-05"],
        "confidence": "high"
    },
    # 手动录入的高质量题
    {
        "content": "下列关于酶的描述，正确的是：\nA. 所有酶都是蛋白质\nB. 酶只能催化正向反应\nC. 酶在高温下失活\nD. 酶的活性中心与底物特异性结合",
        "options": "A. 所有酶都是蛋白质\nB. 酶只能催化正向反应\nC. 酶在高温下失活\nD. 酶的活性中心与底物特异性结合",
        "answer": "D",
        "explanation": "酶的活性中心与底物特异性结合，这是酶催化反应的基础。有些酶是RNA（核酶），酶也可以催化逆反应，高温使酶变性失活。",
        "quality_level": QualityLevel.HIGH,
        "difficulty": DifficultyLevel.MEDIUM,
        "source": QuestionSource.MANUAL,
        "source_metadata": {"type": "教辅练习"},
        "node_ids": ["biochem-06"],
        "confidence": "high"
    },
    {
        "content": "糖酵解过程中，丙酮酸在什么条件下进入线粒体：\nA. 有氧条件下\nB. 无氧条件下\nC. 任何条件下都可以\nD. 只在饥饿条件下",
        "options": "A. 有氧条件下\nB. 无氧条件下\nC. 任何条件下都可以\nD. 只在饥饿条件下",
        "answer": "A",
        "explanation": "糖酵解产生的丙酮酸在有氧条件下进入线粒体，进行三羧酸循环和氧化磷酸化；在无氧条件下，丙酮酸在细胞质中转化为乳酸或乙醇。",
        "quality_level": QualityLevel.HIGH,
        "difficulty": DifficultyLevel.EASY,
        "source": QuestionSource.MANUAL,
        "source_metadata": {"type": "基础知识题"},
        "node_ids": ["biochem-08-02"],
        "confidence": "high"
    },
    # 手动录入的中质量题
    {
        "content": "脂肪酸β-氧化过程中，每次循环缩短几个碳原子：\nA. 1个\nB. 2个\nC. 3个\nD. 4个",
        "options": "A. 1个\nB. 2个\nC. 3个\nD. 4个",
        "answer": "B",
        "explanation": "脂肪酸β-氧化每次循环从羧基端切下两个碳原子，生成一个乙酰CoA，缩短两个碳原子。",
        "quality_level": QualityLevel.MEDIUM,
        "difficulty": DifficultyLevel.EASY,
        "source": QuestionSource.MANUAL,
        "source_metadata": {"type": "练习题"},
        "node_ids": ["biochem-10-04"],
        "confidence": "high"
    },
    {
        "content": "下列哪个不是DNA复制所需的酶：\nA. DNA聚合酶\nB. 解旋酶\nC. 连接酶\nD. 限制酶",
        "options": "A. DNA聚合酶\nB. 解旋酶\nC. 连接酶\nD. 限制酶",
        "answer": "D",
        "explanation": "限制酶是DNA切割酶，用于基因工程，不参与DNA复制。DNA复制需要DNA聚合酶、解旋酶、连接酶等。",
        "quality_level": QualityLevel.MEDIUM,
        "difficulty": DifficultyLevel.EASY,
        "source": QuestionSource.MANUAL,
        "source_metadata": {"type": "选择题"},
        "node_ids": ["biochem-13-01"],
        "confidence": "high"
    },
    # 手动录入的低质量题（简单记忆题）
    {
        "content": "蛋白质的基本组成单位是：\nA. 核苷酸\nB. 氨基酸\nC. 单糖\nD. 脂肪酸",
        "options": "A. 核苷酸\nB. 氨基酸\nC. 单糖\nD. 脂肪酸",
        "answer": "B",
        "explanation": "蛋白质的基本组成单位是氨基酸，氨基酸通过肽键连接形成多肽链。",
        "quality_level": QualityLevel.LOW,
        "difficulty": DifficultyLevel.EASY,
        "source": QuestionSource.MANUAL,
        "source_metadata": {"type": "基础题"},
        "node_ids": ["biochem-02-02"],
        "confidence": "high"
    },
    {
        "content": "DNA的双螺旋结构是由谁提出的：\nA. 孟德尔\nB. 沃森和克里克\nC. 达尔文\nD. 林奈",
        "options": "A. 孟德尔\nB. 沃森和克里克\nC. 达尔文\nD. 林奈",
        "answer": "B",
        "explanation": "1953年，沃森和克里克提出了DNA双螺旋结构模型。",
        "quality_level": QualityLevel.LOW,
        "difficulty": DifficultyLevel.EASY,
        "source": QuestionSource.MANUAL,
        "source_metadata": {"type": "记忆题"},
        "node_ids": ["biochem-03-03"],
        "confidence": "high"
    }
]


def import_sample_questions():
    """导入示例题目"""
    # 初始化数据库
    init_db()
    logger.info("数据库初始化完成")

    # 创建数据库会话
    db = SessionLocal()

    try:
        imported_count = 0

        for q_data in SAMPLE_QUESTIONS:
            # 检查题目是否已存在（根据内容）
            existing = db.query(Question).filter(
                Question.content == q_data["content"]
            ).first()

            if existing:
                logger.info(f"题目已存在，跳过: {q_data['content'][:30]}...")
                continue

            # 创建题目
            question = Question(
                content=q_data["content"],
                options=q_data["options"],
                answer=q_data["answer"],
                explanation=q_data["explanation"],
                quality_level=q_data["quality_level"],
                difficulty=q_data["difficulty"],
                source=q_data["source"],
                source_metadata=serialize_json(q_data["source_metadata"])
            )
            db.add(question)
            db.flush()  # 获取question.id

            # 创建题目-节点关联
            for node_id in q_data["node_ids"]:
                qn = QuestionNode(
                    question_id=question.id,
                    node_id=node_id,
                    confidence=q_data["confidence"]
                )
                db.add(qn)

            imported_count += 1
            logger.info(f"导入题目 {question.id}: {q_data['content'][:30]}...")

        db.commit()
        logger.info(f"✓ 示例题目导入完成: 共导入 {imported_count} 道题")

        # 统计信息
        total_questions = db.query(Question).count()
        real_exam_count = db.query(Question).filter(
            Question.quality_level == QualityLevel.REAL_EXAM
        ).count()
        high_count = db.query(Question).filter(
            Question.quality_level == QualityLevel.HIGH
        ).count()
        medium_count = db.query(Question).filter(
            Question.quality_level == QualityLevel.MEDIUM
        ).count()
        low_count = db.query(Question).filter(
            Question.quality_level == QualityLevel.LOW
        ).count()

        logger.info(f"题目统计: 总计={total_questions}, 真题={real_exam_count}, 高质量={high_count}, 中质量={medium_count}, 低质量={low_count}")

    except Exception as e:
        logger.error(f"导入失败: {e}")
        db.rollback()
        raise
    finally:
        db.close()


if __name__ == "__main__":
    logger.info("开始导入示例题目...")
    import_sample_questions()
