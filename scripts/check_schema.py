"""检查数据库表结构"""
import sqlite3
from pathlib import Path

def check_schema():
    """检查数据库表结构"""
    db_path = Path(__file__).parent.parent / "data" / "questions.db"

    if not db_path.exists():
        print(f"❌ 数据库文件不存在: {db_path}")
        return

    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()

    print("=== questions 表结构 ===")
    cursor.execute("PRAGMA table_info(questions)")
    columns = cursor.fetchall()

    print("列名 | 类型 | 非空 | 默认值 | 主键")
    print("-" * 60)

    has_partition_id = False
    for col in columns:
        cid, name, type_, notnull, dflt_value, pk = col
        print(f"{name:20s} | {type_:10s} | {notnull:5d} | {str(dflt_value):10s} | {pk}")
        if name == 'partition_id':
            has_partition_id = True

    if has_partition_id:
        print("\n✅ questions 表已有 partition_id 列")
    else:
        print("\n❌ questions 表缺少 partition_id 列")

    print("\n=== 所有表 ===")
    cursor.execute("SELECT name FROM sqlite_master WHERE type='table'")
    for row in cursor.fetchall():
        print(f"  - {row[0]}")

    conn.close()

if __name__ == "__main__":
    check_schema()