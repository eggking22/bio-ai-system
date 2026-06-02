#!/usr/bin/env python3
"""
生物竞赛AI教辅系统 - 综合功能测试
"""
import requests
import json
from typing import Dict, Any, List

BASE_URL = 'http://localhost:8000'

def print_section(title: str):
    """打印分隔符和标题"""
    print(f'\n{"="*70}')
    print(f'  {title}')
    print('='*70)

def print_result(success: bool, message: str):
    """打印测试结果"""
    status = '✓ PASS' if success else '✗ FAIL'
    print(f'{status} - {message}')

def test_health() -> Dict[str, Any]:
    """测试1: 健康检查"""
    print_section('1. 健康检查')
    try:
        response = requests.get(f'{BASE_URL}/', timeout=10)
        data = response.json()
        print_result(response.status_code == 200, f'状态码: {response.status_code}')
        print(f'项目: {data.get("project")}')
        print(f'版本: {data.get("version")}')
        print(f'API文档: {BASE_URL}{data.get("docs")}')
        return {"success": True, "status": response.status_code}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_get_nodes() -> Dict[str, Any]:
    """测试2: 获取所有节点"""
    print_section('2. 获取所有节点')
    try:
        response = requests.get(f'{BASE_URL}/api/v1/nodes', timeout=10)
        nodes = response.json()
        print_result(response.status_code == 200, f'状态码: {response.status_code}, 节点数: {len(nodes)}')
        if nodes:
            print(f'示例节点: {nodes[0]["name"]} ({nodes[0]["id"]})')
        return {"success": True, "status": response.status_code, "count": len(nodes)}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_search_nodes() -> Dict[str, Any]:
    """测试3: 搜索节点"""
    print_section('3. 搜索节点（关键词：蛋白质）')
    try:
        response = requests.get(
            f'{BASE_URL}/api/v1/nodes/search',
            params={'keyword': '蛋白质'},
            timeout=10
        )
        nodes = response.json()
        print_result(response.status_code == 200, f'状态码: {response.status_code}, 找到: {len(nodes)} 个节点')
        if nodes:
            for node in nodes[:3]:
                print(f'  - {node["name"]} ({node["id"]})')
        return {"success": True, "status": response.status_code, "count": len(nodes)}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_get_node_tree() -> Dict[str, Any]:
    """测试4: 获取节点树形结构"""
    print_section('4. 获取节点树形结构')
    try:
        response = requests.get(f'{BASE_URL}/api/v1/nodes/tree', timeout=10)
        chapters = response.json()
        print_result(response.status_code == 200, f'状态码: {response.status_code}, 章节数: {len(chapters)}')
        if chapters:
            for chapter in chapters[:3]:
                print(f'  - 第{chapter["chapter"]}章: {chapter["name"]} ({len(chapter.get("children", []))}节)')
        return {"success": True, "status": response.status_code, "count": len(chapters)}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_import_question_auto() -> Dict[str, Any]:
    """测试5: 题目录入（自动分类）"""
    print_section('5. 题目录入（自动分类）')
    data = {
        'content': '葡萄糖进入红细胞的方式是协助扩散，需要载体蛋白但不消耗能量。',
        'options': 'A.自由扩散\nB.协助扩散\nC.主动运输\nD.胞吞作用',
        'answer': 'B',
        'explanation': '葡萄糖进入红细胞是通过协助扩散，需要载体蛋白协助。',
        'source': 'manual'
    }
    try:
        response = requests.post(f'{BASE_URL}/api/v1/import/question', json=data, timeout=30)
        print_result(response.status_code == 201, f'状态码: {response.status_code}')
        if response.status_code == 201:
            result = response.json()
            print(f'题目ID: {result["id"]}')
            print(f'质量等级: {result["quality_level"]}')
            print(f'难度: {result["difficulty"]}')
            print(f'认知层级: {result["cognitive_level"]}')
            print(f'关联节点: {len(result["nodes"])} 个')
            for node in result["nodes"]:
                print(f'  - {node["node_id"]} (置信度: {node["confidence"]})')
            return {"success": True, "question_id": result["id"], "nodes": result["nodes"]}
        else:
            print(f'响应: {response.text[:200]}')
            return {"success": False, "status": response.status_code}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_import_real_exam() -> Dict[str, Any]:
    """测试6: 真题录入"""
    print_section('6. 真题录入')
    data = {
        'content': '2021年全国联赛第3题：以下关于酶的描述，正确的是...',
        'options': 'A.酶都是蛋白质\nB.酶具有专一性\nC.酶在高温下活性最高\nD.酶只能在细胞内起作用',
        'answer': 'B',
        'explanation': '酶具有专一性，一种酶只能催化一种或一类化学反应。',
        'quality_level': 'real_exam',
        'difficulty': 'medium',
        'source': 'real_exam',
        'source_metadata': {
            'year': 2021,
            'exam_type': '全国联赛'
        }
    }
    try:
        response = requests.post(f'{BASE_URL}/api/v1/import/question', json=data, timeout=30)
        print_result(response.status_code == 201, f'状态码: {response.status_code}')
        if response.status_code == 201:
            result = response.json()
            print(f'题目ID: {result["id"]}')
            print(f'质量等级: {result["quality_level"]}')
            print(f'真题来源: {result["source_metadata"]}')
            return {"success": True, "question_id": result["id"]}
        else:
            print(f'响应: {response.text[:200]}')
            return {"success": False, "status": response.status_code}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_generate_exam() -> Dict[str, Any]:
    """测试7: 生成试卷"""
    print_section('7. 生成试卷')
    data = {
        'name': '测试试卷-蛋白质与核酸',
        'description': '测试组卷功能',
        'node_ids': ['biochem-02', 'biochem-13'],
        'difficulty': 'medium',
        'real_exam_ratio': 0.5,
        'total_questions': 5
    }
    try:
        response = requests.post(f'{BASE_URL}/api/v1/exams/generate', json=data, timeout=10)
        print_result(response.status_code == 201, f'状态码: {response.status_code}')
        if response.status_code == 201:
            result = response.json()
            print(f'试卷ID: {result["id"]}')
            print(f'试卷名称: {result["name"]}')
            print(f'题目总数: {result["total_questions"]}')
            print(f'真题数量: {result["real_exam_count"]}')
            print(f'平均难度: {result["avg_difficulty"]}')
            return {"success": True, "exam_id": result["id"]}
        elif response.status_code == 200:
            result = response.json()
            print(f'响应: {result}')
            return {"success": True, "status": response.status_code}
        else:
            print(f'响应: {response.text[:200]}')
            return {"success": False, "status": response.status_code}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_get_exams() -> Dict[str, Any]:
    """测试8: 获取试卷列表"""
    print_section('8. 获取试卷列表')
    try:
        response = requests.get(f'{BASE_URL}/api/v1/exams', timeout=10)
        exams = response.json()
        print_result(response.status_code == 200, f'状态码: {response.status_code}, 试卷数: {len(exams)}')
        if exams:
            for exam in exams[:3]:
                print(f'  - [{exam["id"]}] {exam["name"]} ({exam["total_questions"]}题)')
        return {"success": True, "status": response.status_code, "count": len(exams)}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def test_generate_question() -> Dict[str, Any]:
    """测试9: 生成题目"""
    print_section('9. 生成题目')
    data = {
        'text': '生成一道关于细胞呼吸的题目',
        'level': '联赛级'
    }
    try:
        response = requests.post(f'{BASE_URL}/api/v1/questions/generate', json=data, timeout=30)
        print_result(response.status_code == 200, f'状态码: {response.status_code}')
        if response.status_code == 200:
            result = response.json()
            question = result.get('question', {})
            print(f'题目: {question.get("content", "")[:100]}...')
            print(f'答案: {question.get("answer")}')
            return {"success": True, "question": question}
        else:
            print(f'响应: {response.text[:200]}')
            return {"success": False, "status": response.status_code}
    except Exception as e:
        print_result(False, f'错误: {e}')
        return {"success": False, "error": str(e)}

def run_all_tests():
    """运行所有测试"""
    print('\n' + '='*70)
    print('  生物竞赛AI教辅系统 - 综合功能测试')
    print('='*70)

    results = {}

    # 运行所有测试
    results['health'] = test_health()
    results['get_nodes'] = test_get_nodes()
    results['search_nodes'] = test_search_nodes()
    results['get_node_tree'] = test_get_node_tree()
    results['import_question_auto'] = test_import_question_auto()
    results['import_real_exam'] = test_import_real_exam()
    results['generate_exam'] = test_generate_exam()
    results['get_exams'] = test_get_exams()
    results['generate_question'] = test_generate_question()

    # 统计结果
    print_section('测试总结')

    passed = sum(1 for r in results.values() if r.get('success', False))
    total = len(results)

    print(f'\n测试总数: {total}')
    print(f'通过: {passed}')
    print(f'失败: {total - passed}')
    print(f'通过率: {passed/total*100:.1f}%')

    print('\n详细结果:')
    for test_name, result in results.items():
        status = '✓' if result.get('success', False) else '✗'
        print(f'  {status} {test_name}')

    if passed == total:
        print('\n🎉 所有测试通过！系统运行正常。')
    else:
        print(f'\n⚠️  有 {total - passed} 个测试失败，请检查日志。')

    return results

if __name__ == '__main__':
    run_all_tests()
