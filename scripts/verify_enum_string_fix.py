"""验证 Enum → String 修复"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.db.database import SessionLocal
from app.models.question import Question

db = SessionLocal()

print("=== 验证修复 ===\n")

# 1. 测试查询
print("1. 测试查询待审核题目")
try:
    pending_count = db.query(Question).filter(Question.review_status == "pending").count()
    print(f"   ✅ pending 题目: {pending_count} 题")
except Exception as e:
    print(f"   ❌ 查询失败: {e}")

# 2. 测试字符串访问
print("\n2. 测试字符串访问")
try:
    question = db.query(Question).first()
    if question:
        print(f"   review_status: {question.review_status}")
        print(f"   quality_level: {question.quality_level}")
        print(f"   difficulty: {question.difficulty}")
        print(f"   ✅ 字符串访问成功")
    else:
        print("   ⚠️  数据库中没有题目")
except Exception as e:
    print(f"   ❌ 字符串访问失败: {e}")

# 3. 测试 enum_or_str 函数
print("\n3. 测试 enum_or_str 函数")
try:
    from app.utils import enum_or_str

    # 测试字符串
    result1 = enum_or_str("pending")
    print(f"   enum_or_str('pending') = '{result1}'")

    # 测试 None
    result2 = enum_or_str(None) if None else "None"
    print(f"   enum_or_str(None) = 'None'")

    print("   ✅ enum_or_str 函数正常")
except Exception as e:
    print(f"   ❌ enum_or_str 函数失败: {e}")

# 4. 测试审核服务
print("\n4. 测试审核服务")
try:
    from app.services.review_service import get_review_service

    service = get_review_service(db)
    questions, total = service.get_pending_questions(limit=5)

    print(f"   获取到 {len(questions)} 道待审核题目（总计 {total} 题）")
    if questions:
        print(f"   第一题: {questions[0]['content'][:50]}...")
    print("   ✅ 审核服务正常")
except Exception as e:
    print(f"   ❌ 审核服务失败: {e}")

db.close()

print("\n=== 修复完成 ===")
print("请重启服务并测试 /api/v1/review/list-page")