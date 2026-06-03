"""执行数据库迁移脚本（避免 PowerShell 编码问题）"""
import sqlite3
import sys
from pathlib import Path

def run_migration():
    """执行数据库迁移"""
    db_path = Path(__file__).parent.parent / "data" / "questions.db"
    sql_path = Path(__file__).parent / "migration_phase2.sql"

    print(f"数据库路径: {db_path}")
    print(f"SQL 脚本: {sql_path}")

    if not db_path.exists():
        print(f"❌ 数据库文件不存在: {db_path}")
        sys.exit(1)

    if not sql_path.exists():
        print(f"❌ SQL 脚本不存在: {sql_path}")
        sys.exit(1)

    # 读取 SQL 文件
    with open(sql_path, 'r', encoding='utf-8') as f:
        sql_content = f.read()

    # 连接数据库
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()

    try:
        # 启用外键约束
        cursor.execute("PRAGMA foreign_keys = ON")

        # 开始事务
        conn.execute("BEGIN TRANSACTION")

        # 执行 SQL 脚本
        cursor.executescript(sql_content)

        # 提交事务
        conn.commit()

        print("✅ 迁移成功完成！")

        # 显示结果
        print("\n=== 分区列表 ===")
        cursor.execute("SELECT * FROM question_bank_partitions")
        for row in cursor.fetchall():
            print(row)

        print("\n=== 审核日志数量 ===")
        cursor.execute("SELECT COUNT(*) as log_count FROM review_logs")
        print(f"日志数: {cursor.fetchone()[0]}")

        print("\n=== 题目分区分布 ===")
        cursor.execute("SELECT partition_id, COUNT(*) as count FROM questions WHERE partition_id IS NOT NULL GROUP BY partition_id")
        for row in cursor.fetchall():
            print(f"分区 {row[0]}: {row[1]} 题")

    except Exception as e:
        # 回滚事务
        conn.rollback()
        print(f"❌ 迁移失败: {e}")
        sys.exit(1)

    finally:
        conn.close()

if __name__ == "__main__":
    run_migration()