"""Neo4j图数据库连接和操作"""
from neo4j import GraphDatabase
from app.config import settings
from loguru import logger
from typing import List, Dict, Optional


class Neo4jDatabase:
    """Neo4j数据库连接类"""

    def __init__(self):
        self.driver = None

    def connect(self):
        """连接到Neo4j数据库"""
        try:
            self.driver = GraphDatabase.driver(
                settings.neo4j_uri,
                auth=(settings.neo4j_username, settings.neo4j_password)
            )
            # 测试连接
            self.driver.verify_connectivity()
            logger.info(f"✓ Neo4j连接成功: {settings.neo4j_uri}")
            return True
        except Exception as e:
            logger.error(f"Neo4j连接失败: {e}")
            return False

    def close(self):
        """关闭连接"""
        if self.driver:
            self.driver.close()
            logger.info("Neo4j连接已关闭")

    def create_node(self, node_id: str, properties: Dict):
        """创建节点"""
        with self.driver.session() as session:
            session.run(
                """
                MERGE (n:Node {id: $id})
                SET n = $properties
                """,
                id=node_id,
                properties=properties
            )

    def create_relationship(self, from_id: str, to_id: str, rel_type: str):
        """创建关系"""
        with self.driver.session() as session:
            session.run(
                """
                MATCH (a:Node {id: $from_id})
                MATCH (b:Node {id: $to_id})
                MERGE (a)-[r:%s]->(b)
                """ % rel_type,
                from_id=from_id,
                to_id=to_id
            )

    def get_node(self, node_id: str) -> Optional[Dict]:
        """获取节点"""
        with self.driver.session() as session:
            result = session.run(
                """
                MATCH (n:Node {id: $id})
                RETURN n
                """,
                id=node_id
            )
            record = result.single()
            if record:
                return dict(record["n"])
            return None

    def get_all_nodes(self) -> List[Dict]:
        """获取所有节点"""
        with self.driver.session() as session:
            result = session.run("MATCH (n:Node) RETURN n")
            return [dict(record["n"]) for record in result]

    def get_node_tree(self) -> List[Dict]:
        """获取节点层级结构"""
        with self.driver.session() as session:
            result = session.run(
                """
                MATCH (n:Node)
                RETURN n
                ORDER BY n.level, n.chapter, n.section_code
                """
            )
            nodes = [dict(record["n"]) for record in result]

            # 构建树形结构
            from collections import defaultdict
            tree = defaultdict(list)
            root_nodes = []

            for node in nodes:
                level = node.get("level", 0)
                if level == 1:
                    root_nodes.append(node)
                else:
                    # 这里简化处理，实际应该根据parent关系构建
                    tree[level].append(node)

            return root_nodes

    def get_questions_by_nodes(self, node_ids: List[str], limit: int = 100) -> List[int]:
        """
        根据节点ID获取关联的题目ID
        注意：这里需要从SQLite获取，因为Neo4j只存储节点关系
        """
        # 这个方法实际应该从SQLite的question_nodes表查询
        # 这里保留接口以便未来扩展
        return []


# 全局Neo4j实例
neo4j_db = Neo4jDatabase()


def get_neo4j():
    """获取Neo4j实例（用于FastAPI依赖注入）"""
    if not neo4j_db.driver:
        neo4j_db.connect()
    return neo4j_db


if __name__ == "__main__":
    # 测试连接
    db = Neo4jDatabase()
    if db.connect():
        print("Neo4j连接成功")
        db.close()
    else:
        print("Neo4j连接失败")
