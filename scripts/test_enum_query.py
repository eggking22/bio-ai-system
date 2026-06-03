"""检查 SQLAlchemy Enum 的实际行为"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.models.question import ReviewStatus
from app.db.database import SessionLocal
from app.models.question import Question
import sqlite3

print("=== ReviewStatus 枚举定义 ===")
print(f"PENDING.name  = {ReviewStatus.PENDING.name}")   # 'PENDING'
print(f"PENDING.value = {ReviewStatus.PENDING.value}") # 'pending'
print(f"str(PENDING)  = {str(ReviewStatus.PENDING)}")   # 'pending'

print("\n=== 数据库中的值 ===")
db_path = Path(__file__).parent.parent / "data" / "questions.db"
conn = sqlite3.connect(str(db_path))
cursor = conn.cursor()

cursor.execute("SELECT review_status FROM questions LIMIT 1")
row = cursor.fetchone()
if row:
    value = row[0]
    print(f"实际存储: '{value}'")
    print(f"长度: {len(value)}")
    print(f"类型: {type(value)}")
    print(f"是否等于 'pending': {value == 'pending'}")
    print(f"是否等于 'PENDING': {value == 'PENDING'}")
else:
    print("没有数据")

conn.close()

print("\n=== 测试 SQLAlchemy 查询 ===")
db = SessionLocal()
try:
    # 测试1：使用枚举对象
    query1 = db.query(Question).filter(Question.review_status == ReviewStatus.PENDING)
    count1 = query1.count()
    print(f"Question.review_status == ReviewStatus.PENDING: {count1} 题")

    # 测试2：使用 .value
    query2 = db.query(Question).filter(Question.review_status == ReviewStatus.PENDING.value)
    count2 = query2.count()
    print(f"Question.review_status == ReviewStatus.PENDING.value: {count2} 题")

    # 测试3：直接用字符串（小写）
    query3 = db.query(Question).filter(Question.review_status == 'pending')
    count3 = query3.count()
    print(f"Question.review_status == 'pending': {count3} 题")

    # 测试4：直接用字符串（大写）
    query4 = db.query(Question).filter(Question.review_status == 'PENDING')
    count4 = query4.count()
    print(f"Question.review_status == 'PENDING': {count4} 题")

finally:
    db.close()

print("\n=== 结论 ===")
if count1 == 17:
    print("✅ 使用 ReviewStatus.PENDING（枚举对象）是正确的")
elif count2 == 17:
    print("✅ 使用 ReviewStatus.PENDING.value 是正确的")
elif count3 == 17:
    print("✅ 使用 'pending'（小写字符串）是正确的")
elif count4 == 17:
    print("✅ 使用 'PENDING'（大写字符串）是正确的")
else:
    print(f"❌ 都不对！pending={count1}, .value={count2}, 'pending'={count3}, 'PENDING'={count4}")