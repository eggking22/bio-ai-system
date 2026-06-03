"""JSON字段辅助函数"""
import json
from typing import Any, Optional, Dict


def serialize_json(value: Any) -> Optional[str]:
    """将Python对象序列化为JSON字符串"""
    if value is None:
        return None
    if isinstance(value, str):
        return value
    try:
        return json.dumps(value, ensure_ascii=False)
    except (TypeError, ValueError) as e:
        # 如果序列化失败，返回字符串表示
        return str(value)


def deserialize_json(value: Optional[str]) -> Optional[Any]:
    """将JSON字符串反序列化为Python对象"""
    if value is None:
        return None
    if not isinstance(value, str):
        return value
    try:
        return json.loads(value)
    except json.JSONDecodeError:
        # 如果解析失败，返回原始字符串
        return value


def normalize_options(raw: Optional[Any]) -> Dict[str, str]:
    """
    规范化选项数据，兼容 JSON 和文本格式

    Args:
        raw: 原始选项数据（JSON 字符串、文本字符串、dict 或 None）

    Returns:
        格式化的选项字典：{"A": "选项A", "B": "选项B", ...}

    Examples:
        >>> normalize_options('{"A":"选项A","B":"选项B"}')
        {"A": "选项A", "B": "选项B"}

        >>> normalize_options('A. 选项A\\nB. 选项B')
        {"A": "选项A", "B": "选项B"}

        >>> normalize_options(None)
        {}
    """
    # 1. 尝试反序列化 JSON
    value = deserialize_json(raw)

    # 2. 如果已经是 dict，直接返回
    if isinstance(value, dict):
        return value

    # 3. 如果是字符串，尝试解析文本格式
    if isinstance(value, str):
        result = {}

        for line in value.splitlines():
            line = line.strip()

            # 匹配格式：A. xxx 或 B、xxx 等
            if (
                len(line) > 2
                and line[0] in "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                and line[1] in [".", "．", "、"]
            ):
                result[line[0]] = line[2:].strip()

        return result

    # 4. 其他情况（None、其他类型），返回空字典
    return {}
