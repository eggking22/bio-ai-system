"""验证修复结果"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.db.database import SessionLocal
from app.models.question import Question

db = SessionLocal()

print("=== 验证修复结果 ===\n")

print("待审核题目（pending）:")
pending_count = db.query(Question).filter(Question.review_status == "pending").count()
print(f"  {pending_count} 题\n")

print("已审核题目（approved）:")
approved_count = db.query(Question).filter(Question.review_status == "approved").count()
print(f"  {approved_count} 题\n")

print("已拒绝题目（rejected）:")
rejected_count = db.query(Question).filter(Question.review_status == "rejected").count()
print(f"  {rejected_count} 题\n")

print("=== 预期结果 ===")
print("  pending: 17")
print("  approved: 0")
print("  rejected: 0")

print("\n=== 修复状态 ===")
if pending_count == 17:
    print("✅ 修复成功！可以正常查询待审核题目了")
else:
    print(f"❌ 修复失败，pending 预期 17 题，实际 {pending_count} 题")

db.close()