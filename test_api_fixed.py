#!/usr/bin/env python3
"""
测试修复后的API
"""
import requests
import json

def test_api():
    base_url = "http://localhost:8000"

    print("🧪 测试修复后的API")
    print("=" * 50)

    # 1. 测试图谱数据API
    print("\n1. 测试图谱数据API")
    try:
        response = requests.get(f"{base_url}/api/v1/graph/data", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"✓ 图谱数据API正常")
            print(f"  节点数: {len(data.get('nodes', []))}")
            print(f"  边数: {len(data.get('links', []))}")
        else:
            print(f"✗ 图谱数据API失败: HTTP {response.status_code}")
    except Exception as e:
        print(f"✗ 图谱数据API异常: {e}")

    # 2. 测试题目列表API（修复后）
    print("\n2. 测试题目列表API（修复后）")
    try:
        response = requests.get(f"{base_url}/api/v1/questions/all?limit=5", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"✓ 题目列表API正常")
            print(f"  总题目数: {data.get('total', 0)}")
            print(f"  返回题目数: {len(data.get('items', []))}")
            if data.get('items'):
                print(f"  示例题目: {data['items'][0].get('content', 'N/A')[:50]}...")
        else:
            print(f"✗ 题目列表API失败: HTTP {response.status_code}")
            print(f"  错误信息: {response.text[:200]}")
    except Exception as e:
        print(f"✗ 题目列表API异常: {e}")

    # 3. 测试搜索API（修复后）
    print("\n3. 测试搜索API（修复后）")
    try:
        response = requests.get(f"{base_url}/api/v1/nodes/search?q=糖&limit=5", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"✓ 搜索API正常")
            print(f"  搜索结果数: {len(data)}")
            if data:
                print(f"  示例节点: {data[0].get('name', 'N/A')}")
        else:
            print(f"✗ 搜索API失败: HTTP {response.status_code}")
            print(f"  错误信息: {response.text[:200]}")
    except Exception as e:
        print(f"✗ 搜索API异常: {e}")

    # 4. 测试节点题目API（修复后）
    print("\n4. 测试节点题目API（修复后）")
    try:
        # 先获取一个有题目的节点
        graph_response = requests.get(f"{base_url}/api/v1/graph/data", timeout=5)
        if graph_response.status_code == 200:
            graph_data = graph_response.json()
            # 找一个实际节点（不是虚拟的domain节点）
            real_nodes = [n for n in graph_data['nodes'] if n['level'] > 0]
            if real_nodes:
                node_id = real_nodes[0]['id']
                response = requests.get(f"{base_url}/api/v1/nodes/{node_id}/questions", timeout=5)
                if response.status_code == 200:
                    data = response.json()
                    print(f"✓ 节点题目API正常")
                    print(f"  节点: {data.get('node', {}).get('name', 'N/A')}")
                    print(f"  题目数: {len(data.get('questions', []))}")
                else:
                    print(f"✗ 节点题目API失败: HTTP {response.status_code}")
            else:
                print("⚠️ 没有找到实际节点进行测试")
        else:
            print("⚠️ 无法获取图谱数据进行节点测试")
    except Exception as e:
        print(f"✗ 节点题目API异常: {e}")

    # 5. 测试domain节点题目API（新增功能）
    print("\n5. 测试domain节点题目API（新增功能）")
    try:
        graph_response = requests.get(f"{base_url}/api/v1/graph/data", timeout=5)
        if graph_response.status_code == 200:
            graph_data = graph_response.json()
            domain_nodes = [n for n in graph_data['nodes'] if n['level'] == 0]
            if domain_nodes:
                domain_id = domain_nodes[0]['id']
                response = requests.get(f"{base_url}/api/v1/nodes/{domain_id}/questions", timeout=5)
                if response.status_code == 200:
                    data = response.json()
                    print(f"✓ Domain节点题目API正常")
                    print(f"  Domain: {data.get('node', {}).get('name', 'N/A')}")
                    print(f"  题目数: {len(data.get('questions', []))}")
                else:
                    print(f"✗ Domain节点题目API失败: HTTP {response.status_code}")
            else:
                print("⚠️ 没有找到domain节点进行测试")
        else:
            print("⚠️ 无法获取图谱数据进行domain测试")
    except Exception as e:
        print(f"✗ Domain节点题目API异常: {e}")

    print("\n" + "=" * 50)
    print("测试完成")

if __name__ == "__main__":
    test_api()