#!/usr/bin/env python3
"""
测试知识图谱前端功能
"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.db.database import get_db
from app.models.node import Node, QuestionNode
from app.models.question import Question

def test_database():
    """测试数据库连接和数据"""
    print("=" * 50)
    print("1. 测试数据库连接")
    print("=" * 50)

    db = next(get_db())

    # 测试节点数据
    total_nodes = db.query(Node).count()
    print(f"✓ 节点总数: {total_nodes}")

    # 测试学科数据
    domains = set([n.domain for n in db.query(Node).all()])
    print(f"✓ 学科数量: {len(domains)}")
    print(f"✓ 学科列表: {sorted(list(domains))}")

    # 测试题目数据
    total_questions = db.query(Question).count()
    print(f"✓ 题目总数: {total_questions}")

    # 测试题目-节点关联
    total_qn = db.query(QuestionNode).count()
    print(f"✓ 题目-节点关联数: {total_qn}")

    # 测试不同层级的节点
    level_counts = {}
    for node in db.query(Node).all():
        level = node.level
        level_counts[level] = level_counts.get(level, 0) + 1

    print(f"✓ 节点层级分布: {level_counts}")

    return True

def test_graph_data_structure():
    """测试知识图谱数据结构"""
    print("\n" + "=" * 50)
    print("2. 测试知识图谱数据结构")
    print("=" * 50)

    db = next(get_db())

    # 创建虚拟domain节点
    all_nodes = db.query(Node).all()
    domains = {}
    for node in all_nodes:
        domain = node.domain
        if domain not in domains:
            domains[domain] = {
                "id": f"domain_{domain}",
                "name": domain,
                "level": 0,
                "domain": domain,
                "chapter": 0,
                "section_code": "",
                "importance": 5,
                "tags": [],
                "prerequisites": [],
                "related": []
            }

    nodes = list(domains.values()) + [node.to_dict() for node in all_nodes]

    print(f"✓ 总节点数 (含虚拟domain): {len(nodes)}")
    print(f"✓ 虚拟domain节点数: {len(domains)}")

    # 创建边
    links = []

    # 所属关系：虚拟domain -> level 1
    for node in all_nodes:
        if node.level == 1:
            domain = node.domain
            if domain in domains:
                links.append({
                    "source": f"domain_{domain}",
                    "target": node.id,
                    "type": "belongs_to"
                })

    # 所属关系：level 1 -> level 2
    for node in all_nodes:
        if node.level == 2:
            parent = db.query(Node).filter(
                Node.level == 1,
                Node.chapter == node.chapter,
                Node.domain == node.domain
            ).first()
            if parent:
                links.append({
                    "source": parent.id,
                    "target": node.id,
                    "type": "belongs_to"
                })

    print(f"✓ 总边数: {len(links)}")

    # 统计边类型
    link_types = {}
    for link in links:
        t = link.get('type', 'unknown')
        link_types[t] = link_types.get(t, 0) + 1

    print(f"✓ 边类型分布: {link_types}")

    return True

def test_search_functionality():
    """测试搜索功能"""
    print("\n" + "=" * 50)
    print("3. 测试搜索功能")
    print("=" * 50)

    db = next(get_db())

    # 测试节点搜索
    search_keyword = "糖"
    results = db.query(Node).filter(Node.name.contains(search_keyword)).limit(10).all()

    print(f"✓ 搜索 '{search_keyword}' 的节点: {len(results)} 个")
    for node in results[:5]:
        print(f"  - {node.name} ({node.domain})")

    # 测试题目搜索
    question_keyword = "下列"
    q_results = db.query(Question).filter(Question.content.contains(question_keyword)).limit(5).all()

    print(f"✓ 搜索 '{question_keyword}' 的题目: {len(q_results)} 个")
    for q in q_results[:3]:
        print(f"  - {q.content[:30]}...")

    return True

def test_node_questions():
    """测试节点题目关联"""
    print("\n" + "=" * 50)
    print("4. 测试节点题目关联")
    print("=" * 50)

    db = next(get_db())

    # 找一个有题目的节点
    qn_sample = db.query(QuestionNode).first()
    if not qn_sample:
        print("✗ 没有找到题目-节点关联数据")
        return False

    node = db.query(Node).filter(Node.id == qn_sample.node_id).first()
    question = db.query(Question).filter(Question.id == qn_sample.question_id).first()

    if node and question:
        print(f"✓ 找到节点-题目关联:")
        print(f"  节点: {node.name} ({node.domain})")
        print(f"  题目: {question.content[:50]}...")
        print(f"  置信度: {qn_sample.confidence}")
        return True
    else:
        print("✗ 节点或题目数据不完整")
        return False

def test_filtering():
    """测试筛选功能"""
    print("\n" + "=" * 50)
    print("5. 测试筛选功能")
    print("=" * 50)

    db = next(get_db())

    # 按审核状态筛选
    approved_count = db.query(Question).filter(Question.review_status == 'approved').count()
    pending_count = db.query(Question).filter(Question.review_status == 'pending').count()

    print(f"✓ 已审核题目: {approved_count}")
    print(f"✓ 待审核题目: {pending_count}")

    # 按难度筛选
    from sqlalchemy import func
    difficulty_dist = db.query(Question.difficulty, func.count(Question.id)).group_by(Question.difficulty).all()
    print(f"✓ 难度分布: {dict(difficulty_dist)}")

    return True

def main():
    """主测试函数"""
    print("🧬 生物竞赛AI教辅系统 - 知识图谱功能测试")
    print("=" * 50)

    tests = [
        test_database,
        test_graph_data_structure,
        test_search_functionality,
        test_node_questions,
        test_filtering
    ]

    results = []
    for test in tests:
        try:
            result = test()
            results.append(result)
        except Exception as e:
            print(f"✗ 测试失败: {e}")
            import traceback
            traceback.print_exc()
            results.append(False)

    print("\n" + "=" * 50)
    print("测试总结")
    print("=" * 50)
    passed = sum(results)
    total = len(results)
    print(f"通过: {passed}/{total}")

    if passed == total:
        print("✓ 所有测试通过！")
        print("\n可以访问以下页面:")
        print("  - http://localhost:8000/graph          (知识图谱)")
        print("  - http://localhost:8000/exam-cart       (组卷详情)")
        print("  - http://localhost:8000/question-bank   (题库总览)")
        print("  - http://localhost:8000/docs            (API文档)")
    else:
        print("✗ 部分测试失败，请检查错误信息")

if __name__ == "__main__":
    main()