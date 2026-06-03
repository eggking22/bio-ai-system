"""全局检查枚举常量使用"""
import re
from pathlib import Path

project_root = Path(__file__).parent.parent
app_dir = project_root / "app"

# 定义需要检查的枚举常量
enum_constants = [
    r'ReviewStatus\.',
    r'QualityLevel\.',
    r'DifficultyLevel\.',
    r'QuestionSource\.',
    r'CognitiveLevel\.',
]

# 需要忽略的行（注释、导入、类定义）
ignore_patterns = [
    r'from\s+.*import',
    r'import\s+.*',
    r'class\s+.*:',
    r'#.*ReviewStatus',
    r'#.*QualityLevel',
    r'#.*DifficultyLevel',
    r'#.*QuestionSource',
    r'#.*CognitiveLevel',
    r'__all__',
    r'enum\.',
]

issues = []

# 遍历所有 Python 文件
for py_file in app_dir.rglob("*.py"):
    if "__pycache__" in str(py_file):
        continue

    with open(py_file, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    for line_num, line in enumerate(lines, 1):
        # 跳过忽略的行
        if any(re.search(pattern, line) for pattern in ignore_patterns):
            continue

        # 检查枚举常量
        for pattern in enum_constants:
            if re.search(pattern, line):
                issues.append({
                    'file': str(py_file.relative_to(project_root)),
                    'line': line_num,
                    'content': line.strip(),
                    'pattern': pattern
                })

# 输出结果
if issues:
    print(f"❌ 发现 {len(issues)} 处枚举常量使用：\n")
    for issue in issues:
        print(f"文件: {issue['file']}")
        print(f"行号: {issue['line']}")
        print(f"内容: {issue['content']}")
        print(f"匹配: {issue['pattern']}")
        print("-" * 60)
else:
    print("✅ 没有发现遗留的枚举常量使用！")

# 同时检查 .value 使用（排除正常情况）
print("\n=== 检查 .value 使用 ===")
value_issues = []

for py_file in app_dir.rglob("*.py"):
    if "__pycache__" in str(py_file):
        continue

    with open(py_file, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    for line_num, line in enumerate(lines, 1):
        # 跳过注释和导入
        if '#' in line and line.index('#') < line.find('.value'):
            continue
        if 'from enum import' in line or 'import enum' in line:
            continue
        if 'hasattr(value, "value")' in line:
            continue

        if '.value' in line and not any(x in line for x in ['__all__', 'enum']):
            value_issues.append({
                'file': str(py_file.relative_to(project_root)),
                'line': line_num,
                'content': line.strip()
            })

if value_issues:
    print(f"⚠️  发现 {len(value_issues)} 处 .value 使用（需要人工确认）：\n")
    for issue in value_issues[:10]:  # 只显示前10个
        print(f"{issue['file']}:{issue['line']}")
        print(f"  {issue['content']}")
else:
    print("✅ 没有发现可疑的 .value 使用！")