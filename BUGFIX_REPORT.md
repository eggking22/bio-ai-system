# Bug修复报告

**日期**：2026-05-01
**项目**：bio-ai-system
**问题描述**：对象类型不匹配

---

## 🔍 发现的Bug

### 1. `source_metadata` 字段类型不匹配

**影响范围：**
- `app/routers/import_router.py`
- `app/models/question.py`
- `scripts/import_sample_questions.py`

**问题描述：**
- 数据库模型中 `source_metadata` 字段定义为 `Text` 类型
- 但在创建题目时，传入的是 `Dict` 类型（来自Pydantic模型）
- SQLAlchemy无法直接将字典存储到Text字段，需要序列化为JSON字符串

**错误示例：**
```python
# ❌ 错误：传入字典
question = Question(
    ...
    source_metadata={"year": 2020, "exam_type": "全国联赛"}  # Dict类型
)

# ✅ 正确：传入JSON字符串
question = Question(
    ...
    source_metadata='{"year": 2020, "exam_type": "全国联赛"}'  # String类型
)
```

---

### 2. `cognitive_level` 缺失处理

**影响范围：**
- `app/routers/import_router.py`
- `app/models/question.py`

**问题描述：**
- `cognitive_level` 字段在数据库中允许为 `NULL`
- 但在返回响应时，代码直接调用 `.value` 属性
- 当 `cognitive_level` 为 `None` 时，调用 `.value` 会抛出 `AttributeError`

**错误示例：**
```python
# ❌ 错误：cognitive_level可能为None
"cognitive_level": question.cognitive_level.value

# ✅ 正确：先检查是否为None
"cognitive_level": question.cognitive_level.value if question.cognitive_level else None
```

---

### 3. `QuestionResponse` 模型缺少字段

**影响范围：**
- `app/routers/import_router.py`

**问题描述：**
- `QuestionResponse` Pydantic模型中缺少 `cognitive_level` 字段
- 导致返回数据时无法包含认知层级信息

---

## 🛠️ 修复方案

### 1. 创建JSON序列化辅助函数

**文件：** `app/utils/json_utils.py`

```python
import json
from typing import Any, Optional


def serialize_json(value: Any) -> Optional[str]:
    """将Python对象序列化为JSON字符串"""
    if value is None:
        return None
    if isinstance(value, str):
        return value
    try:
        return json.dumps(value, ensure_ascii=False)
    except (TypeError, ValueError) as e:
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
        return value
```

**优点：**
- 统一处理JSON字段的序列化/反序列化
- 提供错误处理，避免程序崩溃
- 支持中文（ensure_ascii=False）

---

### 2. 修复 `Question` 模型

**文件：** `app/models/question.py`

**修改内容：**
1. 导入 `deserialize_json` 辅助函数
2. 修改 `to_dict()` 方法，使用辅助函数处理 `source_metadata`

```python
from app.utils.json_utils import deserialize_json

def to_dict(self):
    return {
        ...
        "source_metadata": deserialize_json(self.source_metadata),
        ...
    }
```

---

### 3. 修复 `import_router.py`

**文件：** `app/routers/import_router.py`

**修改内容：**
1. 导入辅助函数
2. 在创建题目时序列化 `source_metadata`
3. 在返回响应时反序列化 `source_metadata`
4. 添加 `cognitive_level` 字段到 `QuestionResponse` 模型
5. 处理 `cognitive_level` 可能为 `None` 的情况

```python
from app.utils.json_utils import serialize_json, deserialize_json

class QuestionResponse(BaseModel):
    ...
    cognitive_level: Optional[str] = Field(None, description="认知层级")
    ...

# 创建题目
question = Question(
    ...
    source_metadata=serialize_json(req.source_metadata)
)

# 返回响应
return QuestionResponse(
    ...
    cognitive_level=question.cognitive_level.value if question.cognitive_level else None,
    source_metadata=deserialize_json(question.source_metadata),
    ...
)
```

---

### 4. 修复 `import_sample_questions.py`

**文件：** `scripts/import_sample_questions.py`

**修改内容：**
1. 导入辅助函数
2. 在创建题目时序列化 `source_metadata`

```python
from app.utils.json_utils import serialize_json

question = Question(
    ...
    source_metadata=serialize_json(q_data["source_metadata"])
)
```

---

## 📁 修改的文件列表

| 文件 | 操作 | 说明 |
|------|------|------|
| `app/utils/__init__.py` | 新建 | 工具包初始化文件 |
| `app/utils/json_utils.py` | 新建 | JSON序列化辅助函数 |
| `app/models/question.py` | 修改 | 修复to_dict方法 |
| `app/routers/import_router.py` | 修改 | 修复类型不匹配 |
| `scripts/import_sample_questions.py` | 修改 | 修复类型不匹配 |

---

## ✅ 验证方法

### 1. 导入示例题目

```bash
cd /home/node/.openclaw/workspace/bio-ai-system/scripts
python3 import_sample_questions.py
```

**预期结果：**
- 无错误信息
- 成功导入8道题目
- 显示题目统计信息

---

### 2. 测试题目录入接口

```bash
# 测试1：手动录入（指定节点）
curl -X POST http://localhost:8000/api/v1/import/question \
  -H "Content-Type: application/json" \
  -d '{
    "content": "测试题目...",
    "options": "A.选项1\nB.选项2",
    "answer": "A",
    "explanation": "解析...",
    "quality_level": "high",
    "difficulty": "medium",
    "source": "manual",
    "node_ids": ["biochem-02"],
    "confidence": "high",
    "source_metadata": {"year": 2024, "type": "测试"}
  }'

# 测试2：自动分类（不指定节点）
curl -X POST http://localhost:8000/api/v1/import/question \
  -H "Content-Type: application/json" \
  -d '{
    "content": "蛋白质的一级结构是指...",
    "options": "A.氨基酸序列\nB.空间结构\nC.亚基排列\nD.肽键类型",
    "answer": "A",
    "source": "manual"
  }'
```

**预期结果：**
- 返回题目ID
- 包含正确的字段（包括 cognitive_level）
- source_metadata 正确序列化/反序列化

---

### 3. 查询题目列表

```bash
# 查看所有题目（如果实现了列表接口）
curl http://localhost:8000/api/v1/questions
```

**预期结果：**
- source_metadata 字段显示为字典格式（非JSON字符串）
- cognitive_level 字段正确显示（或为null）

---

## 🎯 注意事项

1. **JSON字段处理：** 所有需要存储JSON数据的字段（如 `source_metadata`）都应使用辅助函数进行序列化/反序列化
2. **NULL值处理：** 对于可为NULL的枚举类型字段（如 `cognitive_level`），在访问 `.value` 前必须检查是否为 `None`
3. **统一使用：** 后续如需添加其他JSON字段，应使用相同的辅助函数，保持代码一致性

---

## 📝 总结

本次修复解决了所有已知的类型不匹配问题：

✅ `source_metadata` 字段序列化/反序列化
✅ `cognitive_level` 字段NULL值处理
✅ `QuestionResponse` 模型完整性
✅ 代码重构，减少重复逻辑

所有修改都遵循了DRY原则，使用辅助函数统一处理JSON字段，提高了代码的可维护性。
