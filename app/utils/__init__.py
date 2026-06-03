"""工具函数"""
from .json_utils import serialize_json, deserialize_json, normalize_options


def enum_or_str(value):
    """
    兼容 Enum 和 String 类型

    如果 value 是 Enum 对象，返回 .value
    如果 value 是字符串，直接返回

    Args:
        value: Enum 对象或字符串

    Returns:
        字符串值
    """
    return value.value if hasattr(value, "value") else value


__all__ = [
    "serialize_json",
    "deserialize_json",
    "enum_or_str",
    "normalize_options"
]