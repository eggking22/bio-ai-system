"""诊断 question.options 的类型"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.db.database import SessionLocal
from app.models.question import Question
from app.services.review_service import get_review_service

db = SessionLocal()

print("=== 诊断 question.options 类型 ===\n")

# 从数据库读取
question = db.query(Question).filter(Question.review_status == "pending").first()

if not question:
    print("❌ 没有待审核题目")
    sys.exit(1)

print("1. 数据库中直接读取：")
print(f"   question.options 类型: {type(question.options)}")
print(f"   question.options 值: {repr(question.options)[:100]}")

print("\n2. 从 review_service 获取：")
try:
    service = get_review_service(db)
    detail = service.get_question_detail(question.id)

    if detail:
        print(f"   detail['options'] 类型: {type(detail['options'])}")
        print(f"   detail['options'] 值: {repr(detail['options'])[:100]}")

        if detail['options']:
            print(f"   是 dict: {isinstance(detail['options'], dict)}")
            print(f"   有 .items(): {hasattr(detail['options'], 'items')}")
        else:
            print("   ⚠️  detail['options'] 为空（False）")
    else:
        print("   ❌ detail 为 None")

except Exception as e:
    print(f"   ❌ 获取详情失败: {e}")
    import traceback
    traceback.print_exc()

db.close()