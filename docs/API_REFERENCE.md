# 生物竞赛 AI 教辅系统 - API 接口汇总

## 基础信息

- **Base URL**: `http://localhost:8000`
- **API Version**: v1
- **Content-Type**: `application/json`

---

## 一、知识图谱接口（Graph）

### 1.1 获取图谱数据

**接口**：`GET /api/v1/graph/data`

**描述**：获取完整的知识图谱数据，包括所有节点和边的关系

**响应**：
```json
{
  "nodes": [
    {
      "id": "domain_生物化学",
      "name": "生物化学",
      "level": 0,
      "domain": "生物化学",
      "path": ["生物化学"]
    }
  ],
  "links": [
    {
      "source": "domain_生物化学",
      "target": "biochem-1",
      "type": "belongs_to"
    }
  ]
}
```

### 1.2 搜索节点

**接口**：`GET /api/v1/nodes/search`

**参数**：
- `q` (string): 搜索关键词
- `limit` (int): 返回数量限制，默认 10

**示例**：
```bash
GET /api/v1/nodes/search?q=糖&limit=5
```

**响应**：
```json
[
  {
    "id": "biochem-1",
    "name": "糖代谢",
    "domain": "生物化学",
    "level": 1,
    "path": ["生物化学", "糖代谢"]
  }
]
```

### 1.3 获取节点题目

**接口**：`GET /api/v1/nodes/{node_id}/questions`

**参数**：
- `node_id` (string): 节点 ID
- `status` (string, optional): 审核状态（approved/pending/rejected）

**示例**：
```bash
GET /api/v1/nodes/biochem-1/questions?status=approved
```

**响应**：
```json
{
  "node": {
    "id": "biochem-1",
    "name": "糖代谢",
    "path": ["生物化学", "糖代谢"]
  },
  "questions": [
    {
      "id": 1,
      "content": "糖酵解的第一个酶是什么？",
      "answer": "己糖激酶",
      "difficulty": "easy",
      "review_status": "approved"
    }
  ]
}
```

### 1.4 获取节点树形结构

**接口**：`GET /api/v1/nodes/tree`

**参数**：
- `domain` (string, optional): 筛选领域

**示例**：
```bash
GET /api/v1/nodes/tree?domain=生物化学
```

---

## 二、题目接口（Questions）

### 2.1 生成题目

**接口**：`POST /api/v1/questions/generate`

**请求体**：
```json
{
  "text": "糖酵解过程的关键步骤是什么？",
  "level": "联赛级"
}
```

**响应**：
```json
{
  "success": true,
  "data": {
    "question": "糖酵解过程的第一步是...？",
    "options": [
      "葡萄糖 → 6-磷酸葡萄糖",
      "葡萄糖 → 丙酮酸",
      "6-磷酸葡萄糖 → 丙酮酸",
      "葡萄糖 → 乳酸"
    ],
    "answer": "A",
    "explanation": "糖酵解的第一步由己糖激酶催化...",
    "difficulty": "medium",
    "knowledge_tags": ["糖酵解", "代谢"]
  }
}
```

### 2.2 批量生成题目

**接口**：`POST /api/v1/questions/batch`

**请求体**：
```json
{
  "texts": [
    "糖酵解的第一个酶是什么？",
    "TCA 循环的起始物质是什么？"
  ],
  "level": "联赛级"
}
```

**响应**：
```json
{
  "success": true,
  "total": 2,
  "data": [...]
}
```

### 2.3 获取题目列表

**接口**：`GET /api/v1/questions/all`

**参数**：
- `keyword` (string, optional): 搜索关键词
- `status` (string, optional): 审核状态（approved/pending/rejected）
- `difficulty` (string, optional): 难度（easy/medium/hard）
- `limit` (int): 返回数量限制，默认 20
- `offset` (int): 偏移量，默认 0

**示例**：
```bash
GET /api/v1/questions/all?limit=5&status=approved&difficulty=medium
```

**响应**：
```json
{
  "success": true,
  "total": 100,
  "limit": 20,
  "offset": 0,
  "data": [
    {
      "id": 1,
      "content": "...",
      "options": "...",
      "answer": "...",
      "explanation": "...",
      "quality_level": "high",
      "difficulty": "medium",
      "review_status": "approved",
      "source": "ai_generated"
    }
  ]
}
```

### 2.4 获取题目详情

**接口**：`GET /api/v1/questions/{question_id}`

**参数**：
- `question_id` (int): 题目 ID

---

## 三、组卷接口（Exams）

### 3.1 生成试卷

**接口**：`POST /api/v1/exams/generate`

**请求体**：
```json
{
  "name": "生物化学测试卷",
  "description": "测试糖代谢相关知识",
  "node_ids": ["biochem-1", "biochem-2"],
  "node_question_counts": {
    "biochem-1": 10,
    "biochem-2": 10
  },
  "difficulty": "medium",
  "real_exam_ratio": 0.5,
  "total_questions": 20
}
```

**响应**：
```json
{
  "id": 1,
  "name": "生物化学测试卷",
  "description": "测试糖代谢相关知识",
  "parameters": {...},
  "total_questions": 20,
  "real_exam_count": 10,
  "avg_difficulty": 2.0,
  "created_at": "2025-06-05T10:00:00",
  "questions": [...]
}
```

### 3.2 获取已选题目

**接口**：`GET /api/v1/exams/from-selected`

**参数**：
- `question_ids` (List[int]): 题目 ID 列表（多个参数）

**示例**：
```bash
GET /api/v1/exams/from-selected?question_ids=3&question_ids=15
```

**响应**：
```json
{
  "success": true,
  "total": 2,
  "data": [
    {
      "id": 3,
      "content": "...",
      "options": "...",
      "answer": "...",
      "explanation": "...",
      "quality_level": "high",
      "difficulty": "medium",
      "nodes": ["biochem-1"]
    }
  ]
}
```

### 3.3 获取试卷列表

**接口**：`GET /api/v1/exams`

**参数**：
- `limit` (int): 返回数量限制，默认 20
- `offset` (int): 偏移量，默认 0

**示例**：
```bash
GET /api/v1/exams?limit=10&offset=0
```

**响应**：
```json
[
  {
    "id": 1,
    "name": "生物化学测试卷",
    "total_questions": 20,
    "created_at": "2025-06-05T10:00:00",
    "questions": [...]
  }
]
```

### 3.4 获取试卷详情

**接口**：`GET /api/v1/exams/{exam_id}`

**参数**：
- `exam_id` (int): 试卷 ID

### 3.5 删除试卷

**接口**：`DELETE /api/v1/exams/{exam_id}`

**参数**：
- `exam_id` (int): 试卷 ID

**响应**：
```json
{
  "message": "试卷 1 已删除"
}
```

---

## 四、审核接口（Review）

### 4.1 获取审核列表

**接口**：`GET /api/v1/review/list`

**参数**：
- `status` (string): 审核状态（pending/approved/rejected）
- `limit` (int): 返回数量限制，默认 20
- `offset` (int): 偏移量，默认 0

**示例**：
```bash
GET /api/v1/review/list?status=pending&limit=10
```

**响应**：
```json
{
  "success": true,
  "total": 50,
  "questions": [
    {
      "id": 1,
      "content": "...",
      "review_status": "pending",
      "created_at": "2025-06-05T10:00:00"
    }
  ]
}
```

### 4.2 审核通过

**接口**：`POST /api/v1/review/{question_id}/approve`

**请求体**：
```json
{
  "comment": "题目质量优秀"
}
```

**响应**：
```json
{
  "success": true,
  "message": "题目审核通过"
}
```

### 4.3 审核拒绝

**接口**：`POST /api/v1/review/{question_id}/reject`

**请求体**：
```json
{
  "comment": "答案有误"
}
```

**响应**：
```json
{
  "success": true,
  "message": "题目审核拒绝"
}
```

### 4.4 获取审核历史

**接口**：`GET /api/v1/review/{question_id}/history`

**参数**：
- `question_id` (int): 题目 ID

**响应**：
```json
[
  {
    "id": 1,
    "reviewer_id": "user_123",
    "status": "approved",
    "comment": "题目质量优秀",
    "created_at": "2025-06-05T10:00:00"
  }
]
```

---

## 五、导入接口（Import）

### 5.1 导入题目

**接口**：`POST /api/v1/import/questions`

**请求体**：
```json
{
  "questions": [
    {
      "content": "题目内容",
      "options": "A. 选项1\nB. 选项2\nC. 选项3\nD. 选项4",
      "answer": "A",
      "explanation": "解析",
      "source": "manual",
      "node_ids": ["biochem-1"]
    }
  ]
}
```

**响应**：
```json
{
  "success": true,
  "imported": 10,
  "failed": 0
}
```

### 5.2 Word 文档导入

**接口**：`POST /api/v1/import/word`

**参数**：
- `file` (File): Word 文档文件

**响应**：
```json
{
  "success": true,
  "imported": 50,
  "failed": 2,
  "errors": [...]
}
```

---

## 六、节点管理接口（Nodes）

### 6.1 获取节点列表

**接口**：`GET /api/v1/nodes`

**参数**：
- `level` (int, optional): 筛选层级
- `domain` (string, optional): 筛选领域
- `chapter` (int, optional): 筛选章节

**示例**：
```bash
GET /api/v1/nodes?level=1&domain=生物化学
```

**响应**：
```json
[
  {
    "id": "biochem-1",
    "name": "糖代谢",
    "level": 1,
    "domain": "生物化学",
    "chapter": 1,
    "section_code": "1.1",
    "importance": 5,
    "tags": ["糖酵解", "TCA循环"],
    "prerequisites": [],
    "related": []
  }
]
```

### 6.2 获取节点详情

**接口**：`GET /api/v1/nodes/{node_id}`

**参数**：
- `node_id` (string): 节点 ID

**响应**：
```json
{
  "id": "biochem-1",
  "name": "糖代谢",
  "level": 1,
  "domain": "生物化学",
  "chapter": 1,
  "section_code": "1.1",
  "importance": 5,
  "tags": ["糖酵解", "TCA循环"],
  "prerequisites": [],
  "related": []
}
```

### 6.3 获取节点树形结构

**接口**：`GET /api/v1/nodes/tree`

**参数**：
- `domain` (string, optional): 筛选领域

**响应**：
```json
[
  {
    "id": "biochem-1",
    "name": "糖代谢",
    "level": 1,
    "children": [
      {
        "id": "biochem-1-1",
        "name": "糖酵解",
        "level": 2,
        "children": []
      }
    ]
  }
]
```

---

## 七、分区管理接口（Partition）

### 7.1 创建分区

**接口**：`POST /api/v1/partitions`

**请求体**：
```json
{
  "name": "生化基础题库",
  "description": "生物化学基础题目集合"
}
```

### 7.2 获取分区列表

**接口**：`GET /api/v1/partitions`

### 7.3 更新分区

**接口**：`PUT /api/v1/partitions/{partition_id}`

### 7.4 删除分区

**接口**：`DELETE /api/v1/partitions/{partition_id}`

---

## 八、管理员接口（Admin）

### 8.1 系统统计

**接口**：`GET /api/v1/admin/stats`

**响应**：
```json
{
  "total_questions": 1000,
  "total_nodes": 200,
  "total_exams": 50,
  "pending_reviews": 20
}
```

### 8.2 健康检查

**接口**：`GET /api/v1/admin/health`

**响应**：
```json
{
  "status": "ok",
  "database": "connected",
  "llm_service": "available"
}
```

---

## 九、通用接口

### 9.1 健康检查

**接口**：`GET /health`

**响应**：
```json
{
  "status": "ok"
}
```

---

## 错误码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 422 | 请求格式正确但语义错误 |
| 500 | 服务器内部错误 |

---

## 注意事项

1. **参数格式**：
   - 列表参数需要重复传递：`?question_ids=1&question_ids=2`
   - 可选参数不传递时使用默认值

2. **分页参数**：
   - `limit`: 每页数量
   - `offset`: 跳过数量（从 0 开始）

3. **状态值**：
   - `review_status`: pending（待审核）、approved（已审核）、rejected（已拒绝）
   - `difficulty`: easy（简单）、medium（中等）、hard（困难）

4. **时间格式**：
   - 使用 ISO 8601 格式：`2025-06-05T10:00:00`

---

**文档版本**：1.0
**最后更新**：2025-06-05