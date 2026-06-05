# 组卷详情页面 422 错误修复 - 前端方案

## 问题原因

**前后端参数格式不匹配**：

**前端传递**（修改前）：
```javascript
const questionIds = state.cart.selected_question_ids.join(',');
const response = await fetch(`/api/v1/exams/from-selected?question_ids=${questionIds}`);
```
- 实际 URL：`/api/v1/exams/from-selected?question_ids=3,15,17`
- 传递逗号分隔的字符串

**后端期望**：
```python
question_ids: List[int] = Query(..., description="题目ID列表")
```
- FastAPI 期望多个参数：`question_ids=3&question_ids=15&question_ids=17`
- 无法解析字符串 → 422 错误

## 修复方案

### 前端修改（exam_cart.js）

**修改位置**：第 46 行附近的 `loadQuestions()` 函数

**修改前**：
```javascript
async function loadQuestions() {
    if (state.cart.selected_question_ids.length === 0) {
        state.questions = [];
        return;
    }

    try {
        const questionIds = state.cart.selected_question_ids.join(',');
        const response = await fetch(`/api/v1/exams/from-selected?question_ids=${questionIds}`);
        const data = await response.json();
        state.questions = data.questions || [];
    } catch (error) {
        console.error('加载题目失败:', error);
        throw error;
    }
}
```

**修改后**：
```javascript
async function loadQuestions() {
    if (state.cart.selected_question_ids.length === 0) {
        state.questions = [];
        return;
    }

    try {
        // 使用重复参数格式，符合 FastAPI List[int] 的要求
        const params = state.cart.selected_question_ids
            .map(id => `question_ids=${encodeURIComponent(id)}`)
            .join('&');

        const response = await fetch(`/api/v1/exams/from-selected?${params}`);
        const data = await response.json();
        state.questions = data.questions || [];
    } catch (error) {
        console.error('加载题目失败:', error);
        throw error;
    }
}
```

**URL 变化**：
- 修改前：`/api/v1/exams/from-selected?question_ids=3,15,17`
- 修改后：`/api/v1/exams/from-selected?question_ids=3&question_ids=15&question_ids=17`

### 后端保持不变（graph.py）

```python
@router.get("/api/v1/exams/from-selected")
async def get_exam_from_selected(
    question_ids: List[int] = Query(..., description="题目ID列表"),
    db: Session = Depends(get_db)
):
    """
    根据选中的题目ID列表获取题目详情

    前端传递格式: question_ids=3&question_ids=15&question_ids=17
    """
    if not question_ids:
        return {
            "questions": [],
            "total": 0
        }

    questions = db.query(Question).filter(Question.id.in_(question_ids)).all()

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
Request URL: /api/v1/exams/from-selected?question_ids=3&question_ids=15&question_ids=17
Status Code: 200 OK
```

**不应再看到**：
```
Request URL: /api/v1/exams/from-selected?question_ids=3,15,17
Status Code: 422 Unprocessable Entity
```

### 5. 手动测试 API
```bash
# 正常情况
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3&question_ids=15&question_ids=17"

# 单个ID
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3"

# 空列表（不传参数）
curl "http://localhost:8000/api/v1/exams/from-selected"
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

## 验证清单

- [ ] 组卷详情页面正常显示已选题目
- [ ] 浏览器控制台没有 422 错误
- [ ] Network 标签显示正确的 URL 格式（多个 question_ids 参数）
- [ ] 从图谱页面添加题目后，组卷详情能立即更新
- [ ] 从题库页面添加题目后，组卷详情能正常显示
- [ ] 移除题目后，组卷详情能正确更新
- [ ] 清空组卷后，页面显示"暂无题目"

## 技术说明

### FastAPI List[int] 参数解析

当后端定义：
```python
question_ids: List[int] = Query(...)
```

FastAPI 期望的请求格式：
```
GET /api/v1/exams/from-selected?question_ids=1&question_ids=2&question_ids=3
```

FastAPI 会自动解析为：
```python
question_ids = [1, 2, 3]
```

### URL 编码

使用 `encodeURIComponent(id)` 确保特殊字符正确编码：
```javascript
const params = state.cart.selected_question_ids
    .map(id => `question_ids=${encodeURIComponent(id)}`)
    .join('&');
```

虽然 ID 通常是数字，但编码是最佳实践。

## 相关文件

| 文件 | 修改内容 |
|------|----------|
| `app/static/js/exam_cart.js` | 修复 URL 参数格式，使用重复参数 |
| `app/routers/graph.py` | 保持 List[int] 定义不变 |

## 总结

**问题**：前端传递逗号分隔字符串，后端期望多个 query 参数
**解决**：前端改为传递重复的 query 参数
**影响范围**：组卷详情页面
**向后兼容**：是（后端无需修改）