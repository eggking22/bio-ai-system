"""测试 normalize_options 函数"""
import sys
from pathlib import Path

# 添加项目根目录到 Python 路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app.utils.json_utils import normalize_options


def test_normalize_options():
    """测试 normalize_options 函数"""

    print("=== 测试 normalize_options() ===\n")

    # 测试 1: JSON 格式
    print("测试 1: JSON 格式")
    json_input = '{"A":"选项A","B":"选项B"}'
    json_output = normalize_options(json_input)
    print(f"输入: {json_input}")
    print(f"输出: {json_output}")
    print(f"类型: {type(json_output)}")
    print(f"预期: {{'A':'选项A','B':'选项B'}}")
    print(f"结果: {'✅' if json_output == {'A': '选项A', 'B': '选项B'} else '❌'}\n")

    # 测试 2: 文本格式
    print("测试 2: 文本格式")
    text_input = 'A. 选项A\nB. 选项B\nC. 选项C\nD. 选项D'
    text_output = normalize_options(text_input)
    print(f"输入: {text_input}")
    print(f"输出: {text_output}")
    print(f"类型: {type(text_output)}")
    print(f"预期: {{'A':'选项A','B':'选项B','C':'选项C','D':'选项D'}}")
    expected = {'A': '选项A', 'B': '选项B', 'C': '选项C', 'D': '选项D'}
    print(f"结果: {'✅' if text_output == expected else '❌'}\n")

    # 测试 3: None
    print("测试 3: None")
    none_output = normalize_options(None)
    print(f"输入: None")
    print(f"输出: {none_output}")
    print(f"类型: {type(none_output)}")
    print(f"预期: {{}}")
    print(f"结果: {'✅' if none_output == {} else '❌'}\n")

    # 测试 4: 空字符串
    print("测试 4: 空字符串")
    empty_output = normalize_options('')
    print(f"输入: ''")
    print(f"输出: {empty_output}")
    print(f"类型: {type(empty_output)}")
    print(f"预期: {{}}")
    print(f"结果: {'✅' if empty_output == {} else '❌'}\n")

    # 测试 5: 中文标点（顿号）
    print("测试 5: 中文标点（顿号）")
    zh_output = normalize_options('A、选项A\nB、选项B')
    print(f"输入: 'A、选项A\\nB、选项B'")
    print(f"输出: {zh_output}")
    print(f"类型: {type(zh_output)}")
    print(f"预期: {{'A':'选项A','B':'选项B'}}")
    print(f"结果: {'✅' if zh_output == {'A': '选项A', 'B': '选项B'} else '❌'}\n")

    # 测试 6: 数据格式不匹配
    print("测试 6: 数据格式不匹配")
    invalid_output = normalize_options('这是选项A\n这是选项B')
    print(f"输入: '这是选项A\\n这是选项B'")
    print(f"输出: {invalid_output}")
    print(f"类型: {type(invalid_output)}")
    print(f"预期: {{}} (无法解析)")
    print(f"结果: {'✅' if invalid_output == {} else '❌'}\n")

    # 测试 7: 真实数据（来自数据库）
    print("测试 7: 真实数据（来自数据库）")
    real_input = 'A. DNA是双链结构\nB. 碱基配对遵循A-T、G-C原则\nC. 两条链平行反向\nD. 磷酸基团位于螺旋内侧'
    real_output = normalize_options(real_input)
    print(f"输入: {real_input}")
    print(f"输出: {real_output}")
    print(f"类型: {type(real_output)}")
    print(f"预期: {{'A':'DNA是双链结构','B':'碱基配对遵循A-T、G-C原则','C':'两条链平行反向','D':'磷酸基团位于螺旋内侧'}}")
    expected_real = {
        'A': 'DNA是双链结构',
        'B': '碱基配对遵循A-T、G-C原则',
        'C': '两条链平行反向',
        'D': '磷酸基团位于螺旋内侧'
    }
    print(f"结果: {'✅' if real_output == expected_real else '❌'}\n")

    print("=== 测试完成 ===")


if __name__ == "__main__":
    test_normalize_options()