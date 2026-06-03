"""测试题目详情获取"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.db.database import SessionLocal
from app.services.review_service import get_review_service

db = SessionLocal()

print("=== 测试题目详情获取 ===\n")

try:
    service = get_review_service(db)

    # 获取第一题的 ID
    from app.models.question import Question
    first_question = db.query(Question).filter(Question.review_status == "pending").first()

    if not first_question:
        print("❌ 没有待审核题目")
        sys.exit(1)

    question_id = first_question.id
    print(f"测试题目 ID: {question_id}\n")

    # 获取详情
    detail = service.get_question_detail(question_id)

    if not detail:
        print("❌ 获取详情失败：返回 None")
        sys.exit(1)

    print("✅ 获取详情成功！\n")
    print("题目信息：")
    print(f"  ID: {detail['id']}")
    print(f"  题干: {detail['content'][:50]}...")
    print(f"  答案: {detail['answer']}")
    print(f"  难度: {detail['difficulty']}")
    print(f"  审核状态: {detail['review_status']}")
    print(f"  知识点数量: {len(detail['nodes'])}")
    print(f"  可选节点数量: {len(detail['all_nodes'])}")

    print("\n✅ 所有测试通过！")

except Exception as e:
    print(f"❌ 测试失败: {e}")
    import traceback
    traceback.print_exc()

finally:
    db.close()