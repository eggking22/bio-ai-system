# 组卷详情页面 422 错误修复

## 问题描述

**错误信息**：
```
api/v1/exams/from-se…stion_ids=3,15,17:1 Failed to load resource: the server responded with a status of 422 (Unprocessable Entity)
```

**用户行为**：
1. 在图谱页面或题目列表中点击"加入组卷"
2. 进入组卷详情页面
3. 已选题目列表为空
4. 浏览器控制台显示 422 错误

## 根本原因

### 后端问题

**错误的参数定义**：
```python
question_ids: List[int] = Query(..., description="题目ID列表")
```

FastAPI 期望前端传递多个参数：
```
question_ids=3&question_ids=15&question_ids=17
```

### 前端实现

**实际的 URL 构建**：
```javascript
// exam_cart.js:46
const response = await fetch(`/api/v1/exams/from-selected?question_ids=${questionIds}`);
```

传递的是逗号分隔的字符串：
```
/api/v1/exams/from-selected?question_ids=3,15,17
```

**不匹配**：
- 前端：单个字符串参数
- 后端：期望多个整数参数
- 结果：422 Unprocessable Entity

## 修复方案

### 后端修改（graph.py）

**修改前**：
```python
@router.get("/api/v1/exams/from-selected")
async def get_exam_from_selected(
    question_ids: List[int] = Query(..., description="题目ID列表"),
    db: Session = Depends(get_db)
):
    questions = db.query(Question).filter(Question.id.in_(question_ids)).all()
    return {
        "questions": [q.to_dict() for q in questions],
        "total": len(questions)
    }
```

**修改后**：
```python
@router.get("/api/v1/exams/from-selected")
async def get_exam_from_selected(
    question_ids: str = Query(..., description="题目ID列表，逗号分隔"),
    db: Session = Depends(get_db)
):
    """
    根据选中的题目ID列表获取题目详情

    前端传递格式: question_ids=3,15,17
    """
    try:
        # 解析逗号分隔的 ID 字符串为整数列表
        id_list = [int(id_str.strip()) for id_str in question_ids.split(',') if id_str.strip()]
    except (ValueError, AttributeError) as e:
        raise HTTPException(status_code=422, detail=f"题目ID格式错误: {question_ids}")

    if not id_list:
        return {
            "questions": [],
            "total": 0
        }

    questions = db.query(Question).filter(Question.id.in_(id_list)).all()

    return {
        "questions": [q.to_dict() for q in questions],
        "total": len(questions)
    }
```

## 测试步骤

### 1. 重启服务器
```bash
cd /home/node/.openclaw/workspace/bio-ai-system
pkill -f "uvicorn app.main:app"
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 2. 测试组卷功能

**方法 1：从图谱页面添加**
1. 访问 `http://localhost:8000/graph`
2. 双击展开某个学科节点
3. 单击某个节点打开题目抽屉
4. 在题目卡片上点击"加入组卷"
5. 点击顶部的"组卷详情"
6. 检查是否能看到已选题目

**方法 2：从题目列表添加**
1. 访问 `http://localhost:8000/question-bank`
2. 勾选一些题目
3. 点击"加入组卷"
4. 点击顶部的"组卷详情"
5. 检查是否能看到已选题目

### 3. 手动测试 API

```bash
# 正常情况
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3,15,17"

# 空列表
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids="

# 单个ID
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3"

# 格式错误（应返回422）
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=abc"
```

## 预期结果

### 成功响应（200）
```json
{
  "questions": [
    {
      "id": 3,
      "content": "题目内容...",
      "difficulty": "medium",
      "review_status": "approved",
      ...
    },
    ...
  ],
  "total": 3
}
```

### 空列表（200）
```json
{
  "questions": [],
  "total": 0
}
```

### 格式错误（422）
```json
{
  "detail": "题目ID格式错误: abc"
}
```

## 验证清单

- [ ] 重启服务器后，组卷详情页面能正常显示已选题目
- [ ] 从图谱页面添加题目后，组卷详情能立即更新
- [ ] 从题库页面添加题目后，组卷详情能正常显示
- [ ] 移除题目后，组卷详情能正确更新
- [ ] 清空组卷后，页面显示"暂无题目"
- [ ] 浏览器控制台没有 422 错误

## 相关文件

| 文件 | 修改内容 |
|------|----------|
| `app/routers/graph.py` | 修复 `/api/v1/exams/from-selected` 参数类型 |

## 总结

**问题**：前端传递逗号分隔的字符串，后端期望整数列表
**解决**：后端改为接受字符串并解析为整数列表
**影响范围**：组卷详情页面
**向后兼容**：是（前端无需修改）