#!/usr/bin/env python3
"""
简单的API测试脚本
"""
import sys
sys.path.insert(0, '/home/node/.openclaw/workspace/bio-ai-system')

import asyncio
import requests
from app.db.database import get_db
from app.routers.graph import get_graph_data

async def test_api():
    print("测试知识图谱API...")

    # 测试数据库查询
    try:
        db = next(get_db())
        result = await get_graph_data(db)
        print(f"✓ 数据库查询成功")
        print(f"  节点数: {len(result['nodes'])}")
        print(f"  边数: {len(result['links'])}")

        # 检查domain节点
        domain_nodes = [n for n in result['nodes'] if n['level'] == 0]
        print(f"  Domain节点数: {len(domain_nodes)}")
        print(f"  Domain节点: {[n['name'] for n in domain_nodes[:3]]}")

        # 检查边的类型
        link_types = {}
        for link in result['links']:
            t = link.get('type', 'unknown')
            link_types[t] = link_types.get(t, 0) + 1
        print(f"  边类型: {link_types}")

    except Exception as e:
        print(f"✗ 数据库查询失败: {e}")
        import traceback
        traceback.print_exc()
        return False

    # 测试HTTP API
    try:
        response = requests.get('http://localhost:8000/api/v1/graph/data', timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"✓ HTTP API调用成功")
            print(f"  节点数: {len(data.get('nodes', []))}")
            print(f"  边数: {len(data.get('links', []))}")
        else:
            print(f"✗ HTTP API调用失败: HTTP {response.status_code}")
            print(f"  响应: {response.text[:200]}")
    except Exception as e:
        print(f"✗ HTTP API调用失败: {e}")
        print("  可能服务未启动或端口不是8000")

    return True

if __name__ == "__main__":
    asyncio.run(test_api())