# 组卷详情页面 422 错误修复 - 正确方案

## 问题根本原因

### 路由冲突

**前端请求**：
```
GET /api/v1/exams/from-selected?question_ids=3&question_ids=15
```

**后端路由结构**（修复前）：
```python
# app/routers/exams.py
@router.get("")  # 获取试卷列表
@router.get("/{exam_id}")  # 获取单个试卷详情
@router.get("/health")  # 健康检查
```

**问题**：
- `/api/v1/exams/from-selected` 接口不存在
- 请求被 `@router.get("/{exam_id}")` 动态路由捕获
- FastAPI 尝试执行 `get_exam(exam_id: int)`
- `exam_id = "from-selected"`（字符串）
- 无法转换为 int → 422 Unprocessable Entity

### 为什么前端已修复还报错？

前端已经改为发送多个参数：
```
question_ids=3&question_ids=15
```

但请求的 URL `/api/v1/exams/from-selected` 不存在，所以：
- 无论前端参数格式如何正确
- 后端根本没有这个接口
- 动态路由捕获后无法转换类型 → 422 错误

## 修复方案

### 1. 在正确位置添加接口

**文件**：`app/routers/exams.py`

**添加位置**：`@router.get("/{exam_id}")` 之前

**新增代码**：
```python
@router.get("/from-selected")
async def get_questions_from_selected(
    question_ids: List[int] = Query(..., description="题目ID列表"),
    db: Session = Depends(get_db)
):
    """
    根据已选题目ID获取题目详情

    前端传递格式: question_ids=3&question_ids=15&question_ids=17
    """
    from app.models.node import QuestionNode

    questions = db.query(Question).filter(Question.id.in_(question_ids)).all()

    # 获取题目关联的节点
    node_relations = db.query(QuestionNode).filter(
        QuestionNode.question_id.in_(question_ids)
    ).all()

    question_to_nodes = {}
    for rel in node_relations:
        if rel.question_id not in question_to_nodes:
            question_to_nodes[rel.question_id] = []
        question_to_nodes[rel.question_id].append(rel.node_id)

    return {
        "success": True,
        "total": len(questions),
        "data": [
            {
                "id": q.id,
                "content": q.content,
                "options": q.options,
                "answer": q.answer,
                "explanation": q.explanation,
                "quality_level": enum_or_str(q.quality_level),
                "difficulty": enum_or_str(q.difficulty),
                "nodes": question_to_nodes.get(q.id, [])
            }
            for q in questions
        ]
    }
```

### 2. 添加必要的导入

```python
from fastapi import APIRouter, Depends, HTTPException, Query
```

### 3. 删除重复的接口

**文件**：`app/routers/graph.py`

**删除**：
```python
@router.get("/api/v1/exams/from-selected")
async def get_exam_from_selected(...)
```

这个接口应该在 `exams.py` 中，不应该在 `graph.py` 中。

### 4. 路由顺序验证

**修复后的路由顺序**（exams.py）：
```python
@router.get("")  # 获取试卷列表
@router.get("/from-selected")  # 根据已选ID获取题目 ⭐ 新增
@router.get("/{exam_id}")  # 获取单个试卷详情（动态）
@router.get("/health")  # 健康检查
```

**正确性**：
- ✅ 固定路由在动态路由之前
- ✅ `/from-selected` 不会被 `/{exam_id}` 捕获

## 测试步骤

### 1. 重启服务器
```bash
cd /home/node/.openclaw/workspace/bio-ai-system
pkill -f "uvicorn app.main:app"
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 2. 清除浏览器缓存
- Ctrl+Shift+Delete 清除缓存
- 或使用无痕模式

### 3. 测试组卷功能

**方法 1：从图谱页面添加**
1. 访问 `http://localhost:8000/graph`
2. 双击展开某个学科节点
3. 单击某个节点打开题目抽屉
4. 在题目卡片上点击"加入组卷"
5. 点击顶部的"组卷详情"
6. 检查是否能看到已选题目

**方法 2：从题库页面添加**
1. 访问 `http://localhost:8000/question-bank`
2. 勾选一些题目
3. 点击"加入组卷"
4. 点击顶部的"组卷详情"
5. 检查是否能看到已选题目

### 4. 检查浏览器网络请求
按 F12 打开开发者工具，切换到 Network 标签：

**期望看到的请求**：
```
Request URL: /api/v1/exams/from-selected?question_ids=3&question_ids=15
Status Code: 200 OK
```

**不应再看到**：
```
Status Code: 422 Unprocessable Entity
```

### 5. 手动测试 API
```bash
# 正常情况
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3&question_ids=15"

# 单个ID
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3"

# 空列表（不传参数，应返回验证错误）
curl "http://localhost:8000/api/v1/exams/from-selected"
```

## 预期结果

### 成功响应（200）
```json
{
  "success": true,
  "total": 2,
  "data": [
    {
      "id": 3,
      "content": "题目内容...",
      "options": "...",
      "answer": "...",
      "explanation": "...",
      "quality_level": "high",
      "difficulty": "medium",
      "nodes": ["genetics-17", "genetics-18"]
    },
    ...
  ]
}
```

## 验证清单

- [ ] 重启服务器后，组卷详情页面能正常显示已选题目
- [ ] 浏览器控制台没有 422 错误
- [ ] Network 标签显示请求成功（200 OK）
- [ ] 从图谱页面添加题目后，组卷详情能立即更新
- [ ] 从题库页面添加题目后，组卷详情能正常显示
- [ ] 移除题目后，组卷详情能正确更新
- [ ] 清空组卷后，页面显示"暂无题目"

## 相关文件修改

| 文件 | 修改内容 |
|------|----------|
| `app/routers/exams.py` | 新增 `/from-selected` 接口，添加 Query 导入 |
| `app/routers/graph.py` | 删除重复的 `/from-selected` 接口 |

## 技术说明

### FastAPI 路由匹配顺序

FastAPI 按照路由定义的顺序匹配：

```python
# ❌ 错误顺序
@router.get("/{exam_id}")  # 会捕获所有路径，包括 from-selected
@router.get("/from-selected")  # 永远不会被访问

# ✅ 正确顺序
@router.get("")  # 固定路由
@router.get("/from-selected")  # 固定路由
@router.get("/{exam_id}")  # 动态路由
```

### 为什么 graph.py 中不应该有这个接口？

- `/api/v1/exams/...` 路径属于 exams 业务域
- 应该在 `exams.py` 中定义，而不是 `graph.py`
- 避免路由冲突和维护困难

## 总结

**问题根因**：
- 前端请求的接口不存在
- 被动态路由捕获，类型转换失败 → 422 错误
- 前端参数格式已正确，但后端缺少接口

**解决方案**：
- 在正确的文件（exams.py）中添加接口
- 确保路由顺序正确（固定路由在动态路由之前）
- 删除重复的错误接口

**影响范围**：组卷详情页面
**向后兼容**：是