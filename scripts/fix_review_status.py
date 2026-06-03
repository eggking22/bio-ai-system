"""将数据库中的 review_status 从大写改为小写"""
import sqlite3
from pathlib import Path

db_path = Path(__file__).parent.parent / "data" / "questions.db"
conn = sqlite3.connect(str(db_path))
cursor = conn.cursor()

print("=== 检查当前值 ===")
cursor.execute("SELECT review_status FROM questions LIMIT 3")
for row in cursor.fetchall():
    print(f"  值: '{row[0]}'")

print("\n=== 统计 ===")
cursor.execute("SELECT review_status, COUNT(*) FROM questions GROUP BY review_status")
for row in cursor.fetchall():
    print(f"  '{row[0]}': {row[1]} 题")

# 尝试更新
print("\n=== 尝试更新 ===")
try:
    cursor.execute("UPDATE questions SET review_status = 'pending' WHERE review_status = 'PENDING'")
    affected = cursor.rowcount
    conn.commit()
    print(f"✅ 更新了 {affected} 行")

    if affected > 0:
        print("\n=== 更新后统计 ===")
        cursor.execute("SELECT review_status, COUNT(*) FROM questions GROUP BY review_status")
        for row in cursor.fetchall():
            print(f"  '{row[0]}': {row[1]} 题")

except Exception as e:
    conn.rollback()
    print(f"❌ 更新失败: {e}")

conn.close()