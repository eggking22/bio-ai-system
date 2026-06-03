"""检查 Web 服务使用的数据库"""
import sqlite3
from pathlib import Path

# 这里的路径和 database.py 中的一致
db_path = Path(__file__).parent.parent / "data" / "questions.db"

print(f"数据库路径: {db_path}")
print(f"文件存在: {db_path.exists()}")

if db_path.exists():
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()

    print("\n=== 题目审核状态分布 ===")
    cursor.execute("SELECT review_status, COUNT(*) FROM questions GROUP BY review_status")
    for row in cursor.fetchall():
        print(f"  {row[0]:15s}: {row[1]} 题")

    print("\n=== 所有题目 ===")
    cursor.execute("SELECT id, content, review_status FROM questions LIMIT 5")
    for row in cursor.fetchall():
        print(f"  ID {row[0]}: {row[1][:50]}... ({row[2]})")

    conn.close()
else:
    print("数据库文件不存在！")