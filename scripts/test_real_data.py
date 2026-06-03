"""测试从数据库读取的选项数据"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.db.database import SessionLocal
from app.models.question import Question
from app.services.review_service import get_review_service

db = SessionLocal()

print("=== 测试数据库中的选项数据 ===\n")

# 获取第一道待审核题目
question = db.query(Question).filter(Question.review_status == "pending").first()

if not question:
    print("❌ 没有待审核题目")
    sys.exit(1)

print(f"题目 ID: {question.id}")
print(f"题干: {question.content[:50]}...\n")

# 1. 直接从数据库读取
print("1. 数据库原始数据:")
print(f"   options 类型: {type(question.options)}")
print(f"   options 值: {repr(question.options)[:100]}")

# 2. 通过 review_service 获取
print("\n2. 通过 review_service.get_question_detail() 获取:")
try:
    service = get_review_service(db)
    detail = service.get_question_detail(question.id)

    if detail:
        print(f"   detail['options'] 类型: {type(detail['options'])}")
        print(f"   detail['options'] 值:")
        for key, value in detail['options'].items():
            print(f"     {key}: {value}")

        print(f"\n3. 验证:")
        print(f"   是 dict: {isinstance(detail['options'], dict)}")
        print(f"   有 .items(): {hasattr(detail['options'], 'items')}")

        if detail['options']:
            print(f"   选项数量: {len(detail['options'])}")
            print(f"   ✅ 数据可以正常显示")
        else:
            print(f"   ⚠️  选项为空")
    else:
        print("   ❌ detail 为 None")

except Exception as e:
    print(f"   ❌ 获取详情失败: {e}")
    import traceback
    traceback.print_exc()

db.close()

print("\n=== 测试完成 ===")
print("如果所有测试通过，重启服务并测试详情页。")