# Word 导入 + 人工审核 API 文档

## 一、Word 导入接口

### 1. 上传 Word 文件并导入题目

**接口**: `POST /api/v1/import/word`

**请求类型**: `multipart/form-data`

**参数**:
- `file`: Word 文件（.docx 或 .doc）

**请求示例**:
```bash
curl -X POST http://localhost:8000/api/v1/import/word \
  -F "file=@biology_questions.docx"
```

**响应示例**:
```json
{
  "success": true,
  "imported": 10,
  "failed": 0,
  "details": [
    {
      "id": 123,
      "number": 1,
      "content": "DNA复制发生在？",
      "answer": "A",
      "nodes": ["biochem-02"],
      "status": "success"
    }
  ],
  "message": "成功导入 10 道题，失败 0 道"
}
```

**错误响应**:
```json
{
  "detail": "文件格式不支持，仅支持 .docx 和 .doc"
}
```

**功能说明**:
1. 解析 Word 文件，自动切分题目
2. 识别题干、选项、答案、解析
3. 调用 AI 自动分类，获取知识点标签
4. 自动建立题目-节点关联
5. 导入的题目默认 `review_status='pending'`
6. 自动去重（根据题干+选项组合）

---

## 二、审核接口

### 1. 获取待审核题目列表（API）

**接口**: `GET /api/v1/review/list`

**查询参数**:
- `keyword` (可选): 搜索关键词
- `limit` (可选): 每页数量，默认 20
- `offset` (可选): 偏移量，默认 0

**请求示例**:
```bash
curl "http://localhost:8000/api/v1/review/list?keyword=DNA&limit=20&offset=0"
```

**响应示例**:
```json
{
  "total": 100,
  "limit": 20,
  "offset": 0,
  "items": [
    {
      "id": 123,
      "content": "DNA复制发生在？",
      "answer": "A",
      "explanation": "解析内容...",
      "options": {
        "A": "DNA是双链结构",
        "B": "碱基配对遵循A-T、G-C原则",
        "C": "两条链平行反向",
        "D": "磷酸基团位于螺旋内侧"
      },
      "review_status": "pending",
      "source_file": "biology_ch1.docx",
      "created_at": "2026-06-02T10:00:00",
      "nodes": [
        {
          "node_id": "biochem-02",
          "name": "DNA复制",
          "confidence": "high"
        }
      ]
    }
  ]
}
```

---

### 2. 获取题目详情（API）

**接口**: `GET /api/v1/review/{id}`

**路径参数**:
- `id`: 题目 ID

**请求示例**:
```bash
curl http://localhost:8000/api/v1/review/123
```

**响应示例**:
```json
{
  "id": 123,
  "content": "DNA复制发生在？",
  "options": {
    "A": "DNA是双链结构",
    "B": "碱基配对遵循A-T、G-C原则",
    "C": "两条链平行反向",
    "D": "磷酸基团位于螺旋内侧"
  },
  "answer": "A",
  "explanation": "解析内容...",
  "quality_level": "low",
  "difficulty": "medium",
  "cognitive_level": null,
  "review_status": "pending",
  "source_file": "biology_ch1.docx",
  "created_at": "2026-06-02T10:00:00",
  "nodes": [
    {
      "node_id": "biochem-02",
      "name": "DNA复制",
      "level": 2,
      "domain": "生物化学",
      "chapter": 3,
      "section_code": "3.2",
      "tags": ["DNA", "复制"],
      "confidence": "high"
    }
  ],
  "all_nodes": [
    {
      "id": "biochem-01",
      "name": "核酸",
      "level": 1,
      "domain": "生物化学",
      "chapter": 1,
      "section_code": "1.0",
      "tags": ["核酸", "分子生物学"]
    }
  ]
}
```

---

### 3. 审核通过

**接口**: `POST /api/v1/review/approve`

**请求体**:
```json
{
  "question_id": 123,
  "reason": "审核通过"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "审核通过"
}
```

---

### 4. 审核拒绝

**接口**: `POST /api/v1/review/reject`

**请求体**:
```json
{
  "question_id": 123,
  "reason": "题目有误"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "审核拒绝"
}
```

---

### 5. 更新题目

**接口**: `POST /api/v1/review/update`

**请求体**:
```json
{
  "question_id": 123,
  "content": "修改后的题干",
  "options": {
    "A": "选项A",
    "B": "选项B",
    "C": "选项C",
    "D": "选项D"
  },
  "answer": "B",
  "explanation": "修改后的解析",
  "node_ids": ["biochem-02", "biochem-03"],
  "auto_approve": false
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "保存成功",
  "auto_approve": false
}
```

**功能说明**:
- `auto_approve=false`: 仅保存修改，不改变审核状态
- `auto_approve=true`: 保存修改并自动审核通过

---

### 6. 重新分类（AI）

**接口**: `POST /api/v1/review/reclassify/{id}`

**路径参数**:
- `id`: 题目 ID

**请求示例**:
```bash
curl -X POST http://localhost:8000/api/v1/review/reclassify/123
```

**响应示例**:
```json
{
  "success": true,
  "result": {
    "node_ids": ["biochem-02", "biochem-03"],
    "cognitive_level": "L2",
    "difficulty": "medium",
    "confidence": "high",
    "reasoning": "题目主要考察DNA复制过程"
  }
}
```

---

## 三、前端页面路由

### 1. Word 导入页面

**路由**: `GET /admin/import`

**功能**:
- 文件拖拽上传
- 进度显示
- 导入结果展示
- 跳转到审核列表

---

### 2. 审核列表页面

**路由**: `GET /api/v1/review/list-page`

**查询参数**:
- `keyword` (可选): 搜索关键词
- `page` (可选): 页码，默认 1
- `size` (可选): 每页数量，默认 20

**功能**:
- 查看待审核题目
- 搜索题干或解析
- 快速通过/拒绝
- 分页
- 跳转到详情页面

---

### 3. 审核详情页面

**路由**: `GET /api/v1/review/detail-page/{id}`

**路径参数**:
- `id`: 题目 ID

**功能**:
- 编辑题干
- 编辑选项
- 编辑答案
- 编辑解析
- 选择知识点标签
- AI 重新分类
- 保存并通过
- 仅保存
- 仅通过
- 拒绝

---

## 四、审核状态说明

### review_status 枚举值

| 值 | 说明 | 用途 |
|----|------|------|
| `pending` | 待审核 | Word 导入题目默认状态 |
| `approved` | 已审核 | 手动录入题目默认状态，审核通过的题目 |
| `rejected` | 已拒绝 | 审核拒绝的题目 |

### 状态流转

```
Word导入
  ↓
pending（待审核）
  ├─→ approved（通过）→ 参与组卷
  └─→ rejected（拒绝）→ 不参与组卷
```

---

## 五、组卷逻辑变更

### 审核状态过滤

**修改位置**: `app/services/exam_service.py`

**变更内容**:
- `_fetch_questions()` 方法增加 `review_status='approved'` 过滤
- 只有审核通过的题目才会被纳入组卷

**影响**:
- ✅ 不影响现有组卷 API 接口
- ⚠️ 需要确保现有数据的 `review_status='approved'`（迁移脚本中已处理）

---

## 六、错误代码

| 错误代码 | 说明 |
|----------|------|
| 400 | 文件格式不支持 |
| 404 | 题目不存在 |
| 500 | 服务器内部错误 |

---

## 七、完整流程示例

### 场景 1: Word 导入 → 审核 → 组卷

1. **上传 Word 文件**
```bash
curl -X POST http://localhost:8000/api/v1/import/word \
  -F "file=@biology_questions.docx"
```

2. **查看待审核题目**
```bash
curl http://localhost:8000/api/v1/review/list
```

3. **审核通过**
```bash
curl -X POST http://localhost:8000/api/v1/review/approve \
  -H "Content-Type: application/json" \
  -d '{"question_id": 123}'
```

4. **组卷（自动过滤审核通过的题目）**
```bash
curl -X POST http://localhost:8000/api/v1/exams/generate \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试试卷",
    "node_ids": ["biochem-02"],
    "difficulty": "medium",
    "real_exam_ratio": 0.5
  }'
```

---

### 场景 2: 修改题目并重新分类

1. **修改题目并保存**
```bash
curl -X POST http://localhost:8000/api/v1/review/update \
  -H "Content-Type: application/json" \
  -d '{
    "question_id": 123,
    "content": "修改后的题干",
    "answer": "B",
    "node_ids": ["biochem-02", "biochem-03"],
    "auto_approve": true
  }'
```

2. **或调用 AI 重新分类**
```bash
curl -X POST http://localhost:8000/api/v1/review/reclassify/123
```

---

## 八、注意事项

### Word 文件格式要求

- **题号格式**: 支持 `1.`、`1、`、`1．` 开头
- **选项格式**: 支持 `A.`、`B)`、`（A）` 等格式
- **答案格式**: 支持 `答案：A`、`Answer: A` 等
- **解析格式**: 支持 `解析：xxx`、`Explanation: xxx` 等
- **分隔**: 题目之间用空行分隔

### 去重策略

- **去重依据**: 题干内容 + 选项组合
- **处理方式**: 重复题目跳过，并在返回结果中标记为 `skipped`

### AI 分类失败

- 如果 AI 分类失败，题目仍会被导入
- `node_ids` 为空数组，需要人工指定知识点

### 组卷影响

- 只有 `review_status='approved'` 的题目才会被纳入组卷
- Word 导入的题目默认 `review_status='pending'`，需先审核

---

## 九、测试用例

### Word 导入测试

```bash
# 1. 测试上传
curl -X POST http://localhost:8000/api/v1/import/word \
  -F "file=@test.docx"

# 2. 测试格式错误
curl -X POST http://localhost:8000/api/v1/import/word \
  -F "file=@test.txt"
```

### 审核接口测试

```bash
# 1. 获取待审核列表
curl http://localhost:8000/api/v1/review/list

# 2. 搜索题目
curl "http://localhost:8000/api/v1/review/list?keyword=DNA"

# 3. 获取详情
curl http://localhost:8000/api/v1/review/123

# 4. 审核通过
curl -X POST http://localhost:8000/api/v1/review/approve \
  -H "Content-Type: application/json" \
  -d '{"question_id": 123}'

# 5. 审核拒绝
curl -X POST http://localhost:8000/api/v1/review/reject \
  -H "Content-Type: application/json" \
  -d '{"question_id": 123}'

# 6. 更新题目
curl -X POST http://localhost:8000/api/v1/review/update \
  -H "Content-Type: application/json" \
  -d '{
    "question_id": 123,
    "content": "修改后的题干",
    "answer": "B",
    "auto_approve": true
  }'

# 7. 重新分类
curl -X POST http://localhost:8000/api/v1/review/reclassify/123
```

### 组卷测试

```bash
# 1. 生成试卷（只包含审核通过的题目）
curl -X POST http://localhost:8000/api/v1/exams/generate \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试试卷",
    "node_ids": ["biochem-02"],
    "difficulty": "medium",
    "real_exam_ratio": 0.5
  }'
```