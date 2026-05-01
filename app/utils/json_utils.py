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
