"""检查题目审核状态分布"""
import sqlite3
from pathlib import Path

def check_questions():
    """检查题目审核状态"""
    db_path = Path(__file__).parent.parent / "data" / "questions.db"

    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()

    print("=== 题目审核状态分布 ===")
    cursor.execute("SELECT review_status, COUNT(*) FROM questions GROUP BY review_status")
    for row in cursor.fetchall():
        print(f"  {row[0]:15s}: {row[1]} 题")

    print("\n=== 题目分区状态 ===")
    cursor.execute("SELECT partition_id, COUNT(*) FROM questions GROUP BY partition_id")
    for row in cursor.fetchall():
        partition = f"分区 {row[0]}" if row[0] else "未分配"
        print(f"  {partition:15s}: {row[1]} 题")

    print("\n=== 已审核且未分区的题目 ===")
    cursor.execute("SELECT COUNT(*) FROM questions WHERE partition_id IS NULL AND review_status = 'approved'")
    count = cursor.fetchone()[0]
    print(f"  数量: {count} 题")

    if count > 0:
        print("\n=== 执行修复：将已审核题目归入普通题库 ===")
        cursor.execute("UPDATE questions SET partition_id = 1 WHERE partition_id IS NULL AND review_status = 'approved'")
        conn.commit()
        print(f"  ✅ 已更新 {cursor.rowcount} 题")

    conn.close()

if __name__ == "__main__":
    check_questions()