"""测试 ReviewStatus 枚举"""
from app.models.question import ReviewStatus

print("ReviewStatus.PENDING 的属性：")
print(f"  .name  = {ReviewStatus.PENDING.name}")   # 应该是 'PENDING'
print(f"  .value = {ReviewStatus.PENDING.value}") # 应该是 'pending'
print(f"  str()  = {str(ReviewStatus.PENDING)}")  # 应该是 'pending'

# 数据库查询测试
import sqlite3
from pathlib import Path

db_path = Path(__file__).parent.parent / "data" / "questions.db"
conn = sqlite3.connect(str(db_path))
cursor = conn.cursor()

print("\n=== 数据库测试 ===")

# 测试1：使用小写（正确的值）
cursor.execute("SELECT COUNT(*) FROM questions WHERE review_status = ?", ('pending',))
print(f"小写查询 ('pending'): {cursor.fetchone()[0]} 题")

# 测试2：使用大写（错误的值）
cursor.execute("SELECT COUNT(*) FROM questions WHERE review_status = ?", ('PENDING',))
print(f"大写查询 ('PENDING'): {cursor.fetchone()[0]} 题")

conn.close()