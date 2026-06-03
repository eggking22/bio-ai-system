"""修复 Enum 字段的值为小写"""
import sqlite3
from pathlib import Path

db_path = Path(__file__).parent.parent / "data" / "questions.db"
conn = sqlite3.connect(str(db_path))
cursor = conn.cursor()

print("=== 修复前数据检查 ===")
cursor.execute("SELECT review_status, COUNT(*) FROM questions GROUP BY review_status")
for row in cursor.fetchall():
    print(f"  review_status='{row[0]}': {row[1]} 题")

print("\n=== 开始修复 ===")

# 修复 review_status
cursor.execute("UPDATE questions SET review_status = lower(review_status) WHERE review_status IS NOT NULL")
print(f"✅ 修复 review_status: {cursor.rowcount} 行")

# 修复 quality_level
cursor.execute("UPDATE questions SET quality_level = lower(quality_level) WHERE quality_level IS NOT NULL")
print(f"✅ 修复 quality_level: {cursor.rowcount} 行")

# 修复 difficulty
cursor.execute("UPDATE questions SET difficulty = lower(difficulty) WHERE difficulty IS NOT NULL")
print(f"✅ 修复 difficulty: {cursor.rowcount} 行")

# 修复 source
cursor.execute("UPDATE questions SET source = lower(source) WHERE source IS NOT NULL")
print(f"✅ 修复 source: {cursor.rowcount} 行")

conn.commit()

print("\n=== 修复后数据检查 ===")
cursor.execute("SELECT review_status, COUNT(*) FROM questions GROUP BY review_status")
for row in cursor.fetchall():
    print(f"  review_status='{row[0]}': {row[1]} 题")

conn.close()
print("\n✅ 数据修复完成！")