"""导入知识节点到数据库"""
import json
import sys
from pathlib import Path

# 添加项目根目录到Python路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from loguru import logger


def import_nodes(json_file: str):
    """
    从JSON文件导入知识节点到数据库

    Args:
        json_file: JSON文件路径（如 ../biochem-graph/knowledge-base/verified/biochem-chapters.json）
    """
    # 按需导入，避免在模块加载时就加载所有模型
    from app.db.database import SessionLocal, init_db
    from app.models.node import Node
    from sqlalchemy.orm import Session

    # 初始化数据库
    init_db()
    logger.info("数据库初始化完成")

    # 读取JSON文件
    with open(json_file, 'r', encoding='utf-8') as f:
        nodes_data = json.load(f)

    logger.info(f"读取到 {len(nodes_data)} 个节点")

    # 创建数据库会话
    db = SessionLocal()

    try:
        imported_count = 0
        updated_count = 0

        for node_data in nodes_data:
            # 检查节点是否已存在
            existing_node = db.query(Node).filter(Node.id == node_data['id']).first()

            if existing_node:
                # 更新现有节点
                existing_node.name = node_data['name']
                existing_node.level = node_data['level']
                existing_node.domain = node_data['domain']
                existing_node.chapter = node_data['chapter']
                existing_node.section_code = node_data['section_code']
                existing_node.importance = node_data['importance']
                existing_node.tags = node_data.get('tags', [])
                existing_node.prerequisites = node_data.get('prerequisites', [])
                existing_node.related = node_data.get('related', [])
                updated_count += 1
            else:
                # 创建新节点
                new_node = Node(
                    id=node_data['id'],
                    name=node_data['name'],
                    level=node_data['level'],
                    domain=node_data['domain'],
                    chapter=node_data['chapter'],
                    section_code=node_data['section_code'],
                    importance=node_data['importance'],
                    tags=node_data.get('tags', []),
                    prerequisites=node_data.get('prerequisites', []),
                    related=node_data.get('related', [])
                )
                db.add(new_node)
                imported_count += 1

        db.commit()
        logger.info(f"✓ 导入完成: 新增 {imported_count} 个节点, 更新 {updated_count} 个节点")

        # 统计信息
        total_nodes = db.query(Node).count()
        level1_count = db.query(Node).filter(Node.level == 1).count()
        level2_count = db.query(Node).filter(Node.level == 2).count()
        level3_count = db.query(Node).filter(Node.level == 3).count()

        logger.info(f"节点统计: 总计={total_nodes}, L1={level1_count}, L2={level2_count}, L3={level3_count}")

    except Exception as e:
        logger.error(f"导入失败: {e}")
        db.rollback()
        raise
    finally:
        db.close()


if __name__ == "__main__":
    # 默认文件路径
    json_file = r"D:\openclaw\workspace\biochem-graph\knowledge-base\verified\all_nodes.json"
    # 如果提供了命令行参数，使用参数中的文件路径
    if len(sys.argv) > 1:
        json_file = sys.argv[1]

    logger.info(f"开始导入节点: {json_file}")
    import_nodes(json_file)
