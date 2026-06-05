# bio-ai-system
web of bio-ai-system
# 生物竞赛AI教辅系统

基于知识图谱和LLM的生物竞赛智能组卷系统

## 功能特性

- ✅ **题目录入**：支持手动录入和AI自动分类
- ✅ **题目管理**：质量标签（真题/高质量/中质量/低质量）、难度分级
- ✅ **知识图谱**：120+生物化学知识节点，层级结构
- ✅ **智能组卷**：根据节点、难度、真题覆盖率自动组卷
- ✅ **LLM分类**：自动将题目映射到知识节点

## 技术栈

- **后端框架**：FastAPI
- **数据库**：SQLite（题目） + Neo4j（知识图谱）
- **LLM**：智谱 GLM-4-Flash
- **Python**：3.9+

## 项目结构

```
bio-ai-system/
├── app/
│   ├── agents/          # Agent（题目生成）
│   ├── db/              # 数据库连接
│   ├── models/          # 数据模型
│   ├── routers/         # API路由
│   ├── services/        # 业务服务
│   └── main.py          # FastAPI入口
├── prompts/             # Prompt模板
├── scripts/             # 工具脚本
│   ├── import_nodes.py  # 导入知识节点
│   └── test_api.py      # API测试
├── data/                # 数据文件（自动创建）
│   └── questions.db     # SQLite数据库
├── logs/                # 日志文件
└── requirements.txt     # 依赖包
```

## 快速开始

### 1. 安装依赖

```bash
cd bio-ai-system
pip install -r requirements.txt
```

### 2. 配置环境变量

创建 `.env` 文件：

```env
ZHIPUAI_API_KEY=your_api_key_here
NEO4J_URI=bolt://localhost:7687
NEO4J_USERNAME=neo4j
NEO4J_PASSWORD=neo4j
APP_ENV=development
APP_DEBUG=True
```

### 3. 导入知识节点

```bash
cd scripts
python import_nodes.py
```

### 4. 导入示例题目（可选）

```bash
python import_sample_questions.py
```

这将导入8道示例题目：
- 2道真题（全国联赛）
- 2道高质量题
- 2道中质量题
- 2道低质量题

### 5. 启动服务

### 4. 启动服务

```bash
# 开发模式
cd ..
python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
or
python -m uvicorn app.main:app --reload

# 或直接运行
python app/main.py
```

服务启动后访问：
- API文档：http://localhost:8000/docs
- 根路径：http://localhost:8000/
🌐 Web 界面
管理后台
Word 导入页面: http://localhost:8000/admin/import
上传 Word 文件批量导入题目
人工审核列表: http://localhost:8000/admin/review
查看、搜索、审核待审核题目
📚 API 文档
Swagger UI: http://localhost:8000/docs
交互式 API 文档，可以直接测试接口
ReDoc: http://localhost:8000/redoc
备用 API 文档格式
🔧 根路径
系统信息: http://localhost:8000/
返回项目信息和端点列表
📊 核心接口
Word 导入
POST http://localhost:8000/api/v1/import/word
审核管理
http://localhost:8000/api/v1/review/list-page   #审核主页面
GET  http://localhost:8000/api/v1/review/list          # 获取待审核列表
GET  http://localhost:8000/api/v1/review/{id}         # 获取题目详情
POST http://localhost:8000/api/v1/review/approve      # 审核通过
POST http://localhost:8000/api/v1/review/reject       # 审核拒绝
POST http://localhost:8000/api/v1/review/update       # 更新题目
POST http://localhost:8000/api/v1/review/reclassify/{id}  # AI 重新分类
原有功能（未改动）
GET  http://localhost:8000/api/v1/questions           # 题目生成
GET  http://localhost:8000/api/v1/import              # 题目录入
GET  http://localhost:8000/api/v1/nodes               # 知识节点
GET  http://localhost:8000/api/v1/exams               # 组卷管理
🚀 推荐测试流程
访问 API 文档
测试 Word 导入
访问 http://localhost:8000/admin/import
上传一个测试用的 .docx 文件
测试人工审核
访问 http://localhost:8000/admin/review
查看待审核题目
审核通过或拒绝
测试组卷
在 Swagger UI 中测试 /api/v1/exams/generate
确认只有审核通过的题目被纳入

### 5. 测试API

```bash
cd scripts
python test_api.py
```

## API接口

### 1. 题目录入

#### 导入单题（自动分类）

```bash
POST /api/v1/import/question

{
  "content": "题目内容",
  "options": "A.选项1\nB.选项2\nC.选项3\nD.选项4",
  "answer": "A",
  "explanation": "解析内容",
  "source": "manual"
}
```

#### 真题录入

```bash
POST /api/v1/import/question

{
  "content": "真题内容",
  "options": "...",
  "answer": "A",
  "quality_level": "real_exam",
  "difficulty": "medium",
  "source": "real_exam",
  "source_metadata": {
    "year": 2020,
    "exam_type": "全国联赛"
  }
}
```

### 2. 知识节点查询

#### 获取所有节点

```bash
GET /api/v1/nodes
```

#### 搜索节点

```bash
GET /api/v1/nodes/search?keyword=蛋白质
```

#### 获取节点详情

```bash
GET /api/v1/nodes/biochem-02
```

#### 获取节点树

```bash
GET /api/v1/nodes/tree
```

### 3. 组卷

#### 生成试卷

```bash
POST /api/v1/exams/generate

{
  "name": "测试试卷",
  "description": "试卷描述",
  "node_ids": ["biochem-02", "biochem-03"],
  "difficulty": "medium",
  "real_exam_ratio": 0.5,
  "total_questions": 10
}
```

**参数说明：**
- `node_ids`：选中的知识节点ID列表
- `difficulty`：难度（easy/medium/hard）
- `real_exam_ratio`：真题覆盖率（0.0-1.0）
- `total_questions`：总题目数（可选）
- `node_question_counts`：各节点题目数量（可选，不填则平均分配）

#### 获取试卷列表

```bash
GET /api/v1/exams
```

#### 获取试卷详情

```bash
GET /api/v1/exams/{exam_id}
```

### 4. 题目生成（已有功能）

```bash
POST /api/v1/questions/generate

{
  "text": "生成一道关于蛋白质结构的题目",
  "level": "联赛级"
}
```

## 数据模型

### Question（题目表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 题目ID |
| content | Text | 题目内容 |
| options | Text | 选项（JSON格式） |
| answer | Text | 正确答案 |
| explanation | Text | 解析 |
| quality_level | Enum | 质量等级（real_exam/high/medium/low） |
| difficulty | Enum | 难度（easy/medium/hard） |
| cognitive_level | Enum | 认知层级（L1/L2/L3/L4） |
| source | Enum | 来源（real_exam/ai_generated/manual） |
| source_metadata | Text | 来源元数据（JSON格式） |

### Node（知识节点表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | String | 节点ID（如 biochem-02） |
| name | String | 节点名称 |
| level | Integer | 层级（1=章，2=节，3=小节） |
| domain | String | 领域（如 生物化学） |
| chapter | Integer | 章号 |
| section_code | String | 节编号（如 2.1） |
| importance | Integer | 重要性（1-5） |
| tags | JSON | 标签列表 |
| prerequisites | JSON | 前置节点ID列表 |
| related | JSON | 相关节点ID列表 |

### QuestionNode（题目-节点关联表）

| 字段 | 类型 | 说明 |
|------|------|------|
| question_id | Integer | 题目ID |
| node_id | String | 节点ID |
| confidence | String | 置信度（high/medium/low） |

### Exam（试卷表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 试卷ID |
| name | String | 试卷名称 |
| description | Text | 试卷描述 |
| parameters | JSON | 组卷参数 |
| total_questions | Integer | 题目总数 |
| real_exam_count | Integer | 真题数量 |
| avg_difficulty | Float | 平均难度 |

## 开发指南

### 添加新的API端点

1. 在 `app/routers/` 创建新的路由器文件
2. 在 `app/main.py` 注册路由器

### 添加新的数据模型

1. 在 `app/models/` 创建模型文件
2. 在 `app/db/database.py` 导入模型

### 运行测试

```bash
# 测试单个接口
python scripts/test_api.py --test import

# 测试所有接口
python scripts/test_api.py

# 指定服务URL
python scripts/test_api.py --url http://localhost:8000
```

## 常见问题

### 1. Neo4j连接失败

确保Neo4j服务正在运行：
```bash
# Docker方式启动
docker run -d \
  --name neo4j \
  -p 7474:7474 -p 7687:7687 \
  -e NEO4J_AUTH=neo4j/neo4j \
  neo4j:5.24
```

### 2. 题目自动分类失败

检查：
- `ZHIPUAI_API_KEY` 是否正确
- 网络连接是否正常
- 知识节点是否已导入

### 3. 组卷时题目不足

确保：
- 题库中有足够的题目
- 题目已正确分类到节点

## 下一步计划

- [ ] 前端可视化界面（知识图谱选择）
- [ ] 用户画像系统（Memory Agent）
- [ ] 批量导入题目（CSV/Excel）
- [ ] 题目质量自动评估
- [ ] 自适应测试（根据学生水平组卷）

## 许可证

MIT License
