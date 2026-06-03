"""检查数据库中 review_status 的实际值"""
import sqlite3
from pathlib import Path

db_path = Path(__file__).parent.parent / "data" / "questions.db"
conn = sqlite3.connect(str(db_path))
cursor = conn.cursor()

print("=== 检查 review_status 列的值 ===")
cursor.execute("SELECT review_status FROM questions LIMIT 5")
rows = cursor.fetchall()
for row in rows:
    value = row[0]
    print(f"  值: '{value}' (类型: {type(value).__name__})")
    print(f"  长度: {len(value) if value else 0}, repr: {repr(value)}")

print("\n=== 按不同值查询测试 ===")
# 测试1: 小写
cursor.execute("SELECT COUNT(*) FROM questions WHERE review_status = 'pending'")
count_lower = cursor.fetchone()[0]
print(f"  'pending' (小写): {count_lower} 题")

# 测试2: 大写
cursor.execute("SELECT COUNT(*) FROM questions WHERE review_status = 'PENDING'")
count_upper = cursor.fetchone()[0]
print(f"  'PENDING' (大写): {count_upper} 题")

# 测试3: 检查所有不同的值
print("\n=== 所有不同的 review_status 值 ===")
cursor.execute("SELECT DISTINCT review_status FROM questions")
for row in cursor.fetchall():
    print(f"  '{row[0]}'")

conn.close()

if count_lower == 17:
    print("\n✅ 结论：数据库存储的是小写 'pending'")
    print("   问题：查询使用了大写 'PENDING'")
elif count_upper == 17:
    print("\n❌ 结论：数据库存储的是大写 'PENDING'")
    print("   我的修复错了！")
else:
    print(f"\n⚠️ 数据异常：pending={count_lower}, PENDING={count_upper}")