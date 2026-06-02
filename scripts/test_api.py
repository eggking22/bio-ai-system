"""测试API接口"""
import requests
import json
from typing import Dict, Any


class APITester:
    """API测试器"""

    def __init__(self, base_url: str = "http://localhost:8000"):
        self.base_url = base_url

    def test_health(self) -> Dict[str, Any]:
        """测试健康检查"""
        response = requests.get(f"{self.base_url}/")
        return {"status": response.status_code, "data": response.json()}

    def test_import_question(self) -> Dict[str, Any]:
        """测试题目录入（自动分类）"""
        question = {
            "content": "下列关于蛋白质结构的说法，正确的是：\nA. 一级结构决定空间结构\nB. 二级结构是指肽链的折叠方式\nC. 三级结构是指亚基的排列\nD. 四级结构是指肽链的氨基酸序列",
            "options": json.dumps(["A", "B", "C", "D"]),
            "answer": "A",
            "explanation": "蛋白质的一级结构是指氨基酸的排列顺序，它决定了蛋白质的空间结构和功能。二级结构是指肽链主链的局部空间结构，如α-螺旋和β-折叠。",
            "source": "manual"
        }

        response = requests.post(
            f"{self.base_url}/api/v1/import/question",
            json=question
        )
        return {"status": response.status_code, "data": response.json()}

    def test_import_real_exam(self) -> Dict[str, Any]:
        """测试真题录入"""
        question = {
            "content": "2020年全国中学生生物学联赛第5题：下列关于DNA结构的描述，错误的是：\nA. DNA是双链结构\nB. 碱基配对遵循A-T、G-C原则\nC. 两条链平行反向\nD. 磷酸基团位于螺旋内侧",
            "options": json.dumps(["A", "B", "C", "D"]),
            "answer": "D",
            "explanation": "DNA双螺旋结构中，磷酸基团和脱氧核糖构成骨架，位于螺旋外侧；碱基位于螺旋内侧。",
            "quality_level": "real_exam",
            "difficulty": "medium",
            "source": "real_exam",
            "source_metadata": {
                "year": 2020,
                "exam_type": "全国联赛"
            }
        }

        response = requests.post(
            f"{self.base_url}/api/v1/import/question",
            json=question
        )
        return {"status": response.status_code, "data": response.json()}

    def test_get_nodes(self) -> Dict[str, Any]:
        """测试获取节点列表"""
        response = requests.get(f"{self.base_url}/api/v1/nodes")
        return {"status": response.status_code, "data": response.json()}

    def test_search_nodes(self, keyword: str = "蛋白质") -> Dict[str, Any]:
        """测试节点搜索"""
        response = requests.get(
            f"{self.base_url}/api/v1/nodes/search",
            params={"keyword": keyword}
        )
        return {"status": response.status_code, "data": response.json()}

    def test_generate_exam(self) -> Dict[str, Any]:
        """测试组卷"""
        exam_request = {
            "name": "测试试卷-蛋白质与核酸",
            "description": "测试自动组卷功能",
            "node_ids": ["biochem-02", "biochem-03"],
            "difficulty": "medium",
            "real_exam_ratio": 0.5,
            "total_questions": 4
        }

        response = requests.post(
            f"{self.base_url}/api/v1/exams/generate",
            json=exam_request
        )
        return {"status": response.status_code, "data": response.json()}

    def run_all_tests(self):
        """运行所有测试"""
        print("=" * 60)
        print("开始测试API接口")
        print("=" * 60)

        tests = [
            ("健康检查", self.test_health),
            ("获取节点列表", self.test_get_nodes),
            ("搜索节点", lambda: self.test_search_nodes("蛋白质")),
            ("题目录入（自动分类）", self.test_import_question),
            ("真题录入", self.test_import_real_exam),
            ("组卷", self.test_generate_exam),
        ]

        results = []

        for test_name, test_func in tests:
            print(f"\n{test_name}...", end=" ")
            try:
                result = test_func()
                status = "✓ PASS" if result["status"] == 200 else "✗ FAIL"
                print(status)
                results.append((test_name, status, result))
            except Exception as e:
                print(f"✗ ERROR: {e}")
                results.append((test_name, "ERROR", str(e)))

        # 总结
        print("\n" + "=" * 60)
        print("测试总结")
        print("=" * 60)
        passed = sum(1 for _, status, _ in results if status == "✓ PASS")
        total = len(results)
        print(f"通过: {passed}/{total}")
        print(f"失败: {total - passed}/{total}")

        return results


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="测试生物竞赛AI教辅系统API")
    parser.add_argument("--url", default="http://localhost:8000", help="API基础URL")
    parser.add_argument("--test", choices=[
        "health", "nodes", "search", "import", "real-exam", "exam", "all"
    ], default="all", help="测试类型")

    args = parser.parse_args()

    tester = APITester(base_url=args.url)

    if args.test == "all":
        tester.run_all_tests()
    elif args.test == "health":
        print(tester.test_health())
    elif args.test == "nodes":
        print(tester.test_get_nodes())
    elif args.test == "search":
        print(tester.test_search_nodes())
    elif args.test == "import":
        print(tester.test_import_question())
    elif args.test == "real-exam":
        print(tester.test_import_real_exam())
    elif args.test == "exam":
        print(tester.test_generate_exam())
