# 生物竞赛 AI 教辅系统 - 架构与功能文档

## 一、项目概述

**项目名称**：生物竞赛 AI 教辅系统

**版本**：0.2.0

**项目描述**：
基于知识图谱和自适应测试的生物竞赛智能教辅平台，通过 AI 技术为学生提供个性化学习体验。系统集成了题目生成、知识图谱可视化、智能组卷、题目审核等核心功能。

**核心特性**：
- 🧬 知识图谱可视化（D3.js 力导向布局）
- 🤖 AI 题目生成（智谱 GLM 模型）
- 📝 智能组卷（基于知识节点和难度）
- ✅ 题目审核流程（多级审核机制）
- 📊 自适应测试（根据知识点推荐）
- 📁 题库管理（分类、标签、筛选）
- 📥 Word 文档导入（批量导入真题）

---

## 二、技术栈

### 后端技术

| 技术 | 版本 | 用途 |
|------|------|------|
| Python | 3.11+ | 主要开发语言 |
| FastAPI | 最新 | Web 框架，提供 RESTful API |
| SQLAlchemy | 最新 | ORM 框架，数据库操作 |
| Pydantic | 最新 | 数据验证和序列化 |
| Loguru | 最新 | 日志管理 |
| uvicorn | 最新 | ASGI 服务器 |

### 前端技术

| 技术 | 用途 |
|------|------|
| HTML5 | 页面结构 |
| CSS3 | 样式设计 |
| JavaScript | 交互逻辑 |
| D3.js v7 | 知识图谱可视化 |
| Bootstrap 5.3 | UI 组件库 |

### AI 服务

| 服务 | 用途 |
|------|------|
| 智谱 GLM-4.7 | 题目生成、质量检查 |
| 智谱 GLM-5 | 高级 AI 任务 |

### 数据库

| 数据库 | 用途 |
|--------|------|
| SQLite | 主要数据库（轻量级） |
| Neo4j | 图数据库（知识图谱存储，可选） |

---

## 三、系统架构

### 3.1 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端层                                │
├─────────────────────────────────────────────────────────────┤
│  知识图谱页面  │  题库管理页面  │  组卷详情页面  │  审核页面  │
│  (graph.html) │(question_bank.html)│(exam_cart.html) │(review.html)│
└─────────────────────────────────────────────────────────────┘
                              ↓ HTTP/JSON
┌─────────────────────────────────────────────────────────────┐
│                      API 路由层                              │
├─────────────────────────────────────────────────────────────┤
│  graph_router  │  questions_router  │  exams_router          │
│  nodes_router  │  review_router     │  admin_router          │
│  import_router │  partition_router  │  word_import_router    │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      业务逻辑层                              │
├─────────────────────────────────────────────────────────────┤
│  QuestionAgent │  ExamService      │  ReviewService         │
│  LLMService     │  ClassifierService│  WordParser            │
│  PartitionService                                    │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      数据访问层                              │
├─────────────────────────────────────────────────────────────┤
│  SQLAlchemy ORM  │  Question  │  Node  │  Exam  │  ReviewLog  │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      数据存储层                              │
├─────────────────────────────────────────────────────────────┤
│  SQLite 数据库  │  Neo4j 图数据库（可选）                     │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                    外部 AI 服务                              │
├─────────────────────────────────────────────────────────────┤
│  智谱 GLM API（题目生成、质量检查）                          │
└─────────────────────────────────────────────────────────────┘
```

### 3.2 目录结构

```
bio-ai-system/
├── app/                          # 应用主目录
│   ├── agents/                   # AI 智能体
│   │   ├── __init__.py
│   │   └── question_agent.py     # 题目生成智能体
│   ├── config.py                 # 配置文件
│   ├── db/                       # 数据库
│   │   ├── __init__.py
│   │   ├── database.py           # SQLite 数据库配置
│   │   └── neo4j_db.py           # Neo4j 数据库配置
│   ├── main.py                   # FastAPI 应用入口
│   ├── models/                   # 数据模型
│   │   ├── __init__.py
│   │   ├── exam.py               # 试卷模型
│   │   ├── node.py               # 知识节点模型
│   │   ├── partition.py          # 题库分区模型
│   │   ├── question.py           # 题目模型
│   │   └── review_log.py         # 审核日志模型
│   ├── routers/                  # API 路由
│   │   ├── __init__.py
│   │   ├── admin.py              # 管理员接口
│   │   ├── exams.py              # 组卷接口
│   │   ├── graph.py              # 图谱接口（包含前端路由）
│   │   ├── import_router.py      # 导入接口
│   │   ├── nodes.py              # 节点接口
│   │   ├── partition.py          # 分区接口
│   │   ├── questions.py          # 题目接口
│   │   ├── review.py             # 审核接口
│   │   └── word_import.py        # Word 导入接口
│   ├── services/                 # 业务逻辑服务
│   │   ├── __init__.py
│   │   ├── classifier_service.py # 题目分类服务
│   │   ├── exam_service.py       # 组卷服务
│   │   ├── llm_service.py        # LLM 服务封装
│   │   ├── partition_service.py  # 分区服务
│   │   ├── review_service.py     # 审核服务
│   │   └── word_parser.py        # Word 解析服务
│   ├── static/                   # 静态文件
│   │   └── js/                   # JavaScript 文件
│   │       ├── exam_cart.js      # 组卷购物车逻辑
│   │       ├── graph.js          # 知识图谱逻辑
│   │       └── question_bank.js  # 题库管理逻辑
│   ├── templates/                # HTML 模板
│   │   ├── debug.html            # 调试页面
│   │   ├── exam_cart.html        # 组卷详情页面
│   │   ├── graph.html            # 知识图谱页面
│   │   ├── import.html           # 导入页面
│   │   ├── question_bank.html    # 题库管理页面
│   │   ├── review_detail.html    # 审核详情页面
│   │   └── review_list.html      # 审核列表页面
│   └── utils/                    # 工具函数
│       ├── __init__.py
│       └── json_utils.py         # JSON 工具函数
├── docs/                         # 文档目录
├── logs/                         # 日志目录
├── prompts/                      # AI 提示词
│   ├── __init__.py
│   └── question_gen.py           # 题目生成提示词
├── scripts/                      # 脚本工具
│   ├── check_*.py                # 各种检查脚本
│   ├── fix_*.py                  # 修复脚本
│   ├── import_nodes.py           # 节点导入脚本
│   └── test_*.py                 # 测试脚本
├── README.md                     # 项目说明
└── requirements.txt              # Python 依赖
```

---

## 四、核心功能模块

### 4.1 知识图谱模块（Graph）

**功能描述**：
提供生物竞赛知识体系的全局可视化，帮助学生理解知识点之间的层次关系和关联。

**主要特性**：
- 🔍 多层级展示（学科 → 章节 → 小节 → 知识点）
- 🔗 关系可视化（所属关系、相关关系、前置关系）
- 🖱️ 交互操作（拖动、缩放、展开/收起）
- 🔎 节点搜索（快速定位知识点）
- 📝 节点题目查看（点击查看关联题目）

**技术实现**：
- 使用 D3.js v7 力导向布局
- 后端一次加载全部节点数据，前端过滤显示
- 使用 localStorage 持久化展开状态
- 性能优化：避免 N+1 查询，使用内存缓存

**主要接口**：
- `GET /api/v1/graph/data` - 获取图谱数据
- `GET /api/v1/nodes/search` - 搜索节点
- `GET /api/v1/nodes/{node_id}/questions` - 获取节点题目

### 4.2 AI 题目生成模块（Question Agent）

**功能描述**：
基于智谱 GLM 模型自动生成高质量的生物竞赛题目，支持批量生成和自动质量检查。

**主要特性**：
- 🤖 智能生成（基于知识点文本）
- 📊 质量评分（自动评估题目质量）
- 🏷️ 知识点标注（自动识别相关知识点）
- 📝 批量处理（支持批量生成）
- ✅ 自动校验（检查答案合理性）

**技术实现**：
- 使用智谱 GLM-4.7 模型
- Prompt Engineering 优化输出格式
- JSON 结构化输出，便于解析
- 异步处理，支持长时间任务

**主要接口**：
- `POST /api/v1/questions/generate` - 生成单道题目
- `POST /api/v1/questions/batch` - 批量生成题目

### 4.3 智能组卷模块（Exam）

**功能描述**：
根据用户选择的知识节点、难度要求、真题比例等参数，自动生成符合要求的试卷。

**主要特性**：
- 🎯 智能选题（基于知识点和难度）
- ⚖️ 难度平衡（控制整体难度分布）
- 📈 真题覆盖（可调整真题比例）
- 📊 统计分析（题目数量、难度分布）
- 💾 试卷保存（支持保存和管理）

**技术实现**：
- 使用贪心算法优化选题
- 难度量化评估（easy=1, medium=2, hard=3）
- 题目-节点关联查询
- 实时更新购物车（localStorage）

**主要接口**：
- `POST /api/v1/exams/generate` - 生成试卷
- `GET /api/v1/exams/from-selected` - 获取已选题目
- `GET /api/v1/exams` - 获取试卷列表
- `GET /api/v1/exams/{exam_id}` - 获取试卷详情
- `DELETE /api/v1/exams/{exam_id}` - 删除试卷

### 4.4 题目审核模块（Review）

**功能描述**：
提供多级审核流程，确保题目质量符合要求。

**主要特性**：
- 📋 待审核列表（查看所有待审核题目）
- ✅ 审核操作（通过/拒绝）
- 💬 审核意见（记录审核原因）
- 📊 状态追踪（pending → approved/rejected）
- 🔄 批量审核（提高审核效率）

**主要接口**：
- `GET /api/v1/review/list` - 获取审核列表
- `POST /api/v1/review/{question_id}/approve` - 通过审核
- `POST /api/v1/review/{question_id}/reject` - 拒绝审核
- `GET /api/v1/review/{question_id}` - 获取题目详情

### 4.5 题库管理模块（Question Bank）

**功能描述**：
提供题目的增删改查、分类管理、筛选查询等功能。

**主要特性**：
- 📝 题目列表（分页显示所有题目）
- 🔍 筛选查询（按难度、状态、来源）
- 🏷️ 标签管理（知识点标签）
- 📥 批量导入（支持 Word 格式）
- 📤 导出功能（支持导出为 Word/Excel）

**主要接口**：
- `GET /api/v1/questions/all` - 获取题目列表
- `GET /api/v1/questions/{question_id}` - 获取题目详情
- `POST /api/v1/questions/create` - 创建题目
- `PUT /api/v1/questions/{question_id}` - 更新题目
- `DELETE /api/v1/questions/{question_id}` - 删除题目

### 4.6 知识节点管理模块（Nodes）

**功能描述**：
管理知识图谱中的节点数据，包括节点的增删改查和关系管理。

**主要特性**：
- 📊 节点列表（查看所有知识节点）
- 🔍 节点搜索（按名称查找）
- 🏷️ 分类筛选（按学科、章节筛选）
- 🔗 关系管理（前置、相关关系）

**主要接口**：
- `GET /api/v1/nodes` - 获取节点列表
- `GET /api/v1/nodes/{node_id}` - 获取节点详情
- `GET /api/v1/nodes/search` - 搜索节点
- `GET /api/v1/nodes/tree` - 获取节点树形结构

### 4.7 导入模块（Import）

**功能描述**：
支持从 Word 文档批量导入题目和知识点，提高数据录入效率。

**主要特性**：
- 📄 Word 解析（自动识别题目格式）
- 🧠 知识点识别（自动标注相关知识点）
- ✅ 格式验证（检查导入数据）
- 📊 导入统计（显示导入结果）

**主要接口**：
- `POST /api/v1/import/questions` - 导入题目
- `POST /api/v1/import/word` - Word 导入

---

## 五、数据库设计

### 5.1 核心数据表

#### Question（题目表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 主键 |
| content | Text | 题目内容 |
| options | Text | 选项（JSON 格式） |
| answer | Text | 正确答案 |
| explanation | Text | 解析 |
| quality_level | String | 质量等级（real_exam/high/medium/low） |
| difficulty | String | 难度（easy/medium/hard） |
| cognitive_level | String | 认知层级（L1/L2/L3/L4） |
| source | String | 题目来源（real_exam/ai_generated/manual/word_import） |
| source_metadata | Text | 来源元数据（JSON 格式） |
| review_status | String | 审核状态（pending/approved/rejected） |
| source_file | String | 来源文件名 |
| partition_id | Integer | 题库分区 ID |
| created_at | DateTime | 创建时间 |
| updated_at | DateTime | 更新时间 |

#### Node（知识节点表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | String | 节点 ID |
| name | String | 节点名称 |
| level | Integer | 层级（0=学科, 1=章, 2=节, 3=小节） |
| domain | String | 所属学科 |
| chapter | Integer | 所属章节 |
| section_code | String | 小节编码 |
| importance | Integer | 重要程度 |
| tags | Text | 标签（JSON 数组） |
| prerequisites | Text | 前置知识点（JSON 数组） |
| related | Text | 相关知识点（JSON 数组） |
| created_at | DateTime | 创建时间 |
| updated_at | DateTime | 更新时间 |

#### Exam（试卷表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 主键 |
| name | String | 试卷名称 |
| description | Text | 试卷描述 |
| parameters | Text | 组卷参数（JSON 格式） |
| total_questions | Integer | 题目总数 |
| real_exam_count | Integer | 真题数量 |
| avg_difficulty | Float | 平均难度 |
| created_at | DateTime | 创建时间 |

#### QuestionNode（题目-节点关联表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 主键 |
| question_id | Integer | 题目 ID |
| node_id | String | 节点 ID |

#### ExamQuestion（试卷-题目关联表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 主键 |
| exam_id | Integer | 试卷 ID |
| question_id | Integer | 题目 ID |
| order_number | Integer | 题目顺序 |

#### ReviewLog（审核日志表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 主键 |
| question_id | Integer | 题目 ID |
| reviewer_id | String | 审核人 ID |
| status | String | 审核状态 |
| comment | Text | 审核意见 |
| created_at | DateTime | 创建时间 |

#### Partition（题库分区表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Integer | 主键 |
| name | String | 分区名称 |
| description | Text | 分区描述 |
| created_at | DateTime | 创建时间 |

---

## 六、API 接口文档

### 6.1 知识图谱接口

#### 获取图谱数据
```
GET /api/v1/graph/data
```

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

#### 搜索节点
```
GET /api/v1/nodes/search?q=糖&limit=10
```

#### 获取节点题目
```
GET /api/v1/nodes/{node_id}/questions?status=approved
```

### 6.2 题目接口

#### 生成题目
```
POST /api/v1/questions/generate
Content-Type: application/json

{
  "text": "糖酵解过程的关键步骤是什么？",
  "level": "联赛级"
}
```

#### 获取题目列表
```
GET /api/v1/questions/all?limit=20&offset=0&status=approved&difficulty=medium
```

**响应**：
```json
{
  "success": true,
  "total": 100,
  "limit": 20,
  "offset": 0,
  "data": [...]
}
```

### 6.3 组卷接口

#### 生成试卷
```
POST /api/v1/exams/generate
Content-Type: application/json

{
  "name": "生物化学测试卷",
  "node_ids": ["biochem-1", "biochem-2"],
  "difficulty": "medium",
  "real_exam_ratio": 0.5,
  "total_questions": 20
}
```

#### 获取已选题目
```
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
      "difficulty": "medium",
      "nodes": ["biochem-1"]
    }
  ]
}
```

### 6.4 审核接口

#### 获取审核列表
```
GET /api/v1/review/list?status=pending&limit=20
```

#### 审核通过
```
POST /api/v1/review/{question_id}/approve
Content-Type: application/json

{
  "comment": "题目质量优秀"
}
```

#### 审核拒绝
```
POST /api/v1/review/{question_id}/reject
Content-Type: application/json

{
  "comment": "答案有误"
}
```

---

## 七、前端页面

### 7.1 知识图谱页面（/graph）

**功能**：
- 知识图谱可视化
- 节点展开/收起
- 节点搜索
- 点击查看题目

**技术栈**：
- D3.js v7 力导向布局
- 原生 JavaScript
- CSS3 动画

**交互**：
- 单击节点：打开题目抽屉
- 双击节点：展开/收起子节点
- 拖动节点：调整位置
- 滚轮缩放：放大/缩小

### 7.2 题库管理页面（/question-bank）

**功能**：
- 题目列表展示
- 筛选和搜索
- 批量操作

**特性**：
- 分页显示
- 实时筛选
- 加入组卷

### 7.3 组卷详情页面（/exam-cart）

**功能**：
- 已选题目列表
- 统计信息
- 移除题目

**特性**：
- localStorage 持久化
- 实时更新
- 难度统计

### 7.4 审核页面（/review）

**功能**：
- 待审核题目列表
- 审核操作
- 审核历史

**特性**：
- 批量审核
- 审核意见
- 状态追踪

### 7.5 调试页面（/debug）

**功能**：
- API 测试
- 数据验证
- 性能监控

**特性**：
- 一键测试
- 详细日志
- 性能统计

---

## 八、部署架构

### 8.1 开发环境

```
开发机器
  ├── Python 3.11+
  ├── uvicorn（开发服务器）
  ├── SQLite（数据库）
  └── FastAPI（后端框架）
```

**启动命令**：
```bash
cd bio-ai-system
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 8.2 生产环境（推荐）

```
Nginx（反向代理）
  ├── FastAPI（ASGI 应用）
  │     ├── Gunicorn（WSGI 服务器）
  │     └── Uvicorn（ASGI 服务器）
  ├── PostgreSQL（生产数据库）
  ├── Redis（缓存）
  └── Neo4j（图数据库，可选）
```

**部署命令**：
```bash
# 使用 Gunicorn + Uvicorn
gunicorn app.main:app -w 4 -k uvicorn.workers.UvicornWorker --bind 0.0.0.0:8000
```

### 8.3 Docker 部署（可选）

```dockerfile
FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY . .

EXPOSE 8000

CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
```

---

## 九、性能优化

### 9.1 后端优化

1. **数据库查询优化**
   - 避免 N+1 查询
   - 使用 join 减少查询次数
   - 添加索引（id, level, domain）

2. **缓存策略**
   - 图谱数据缓存
   - Redis 缓存热点数据
   - localStorage 持久化状态

3. **异步处理**
   - 批量生成题目异步执行
   - Word 导入异步处理

### 9.2 前端优化

1. **图谱渲染优化**
   - 懒加载：只加载可见节点
   - 虚拟滚动：大量数据时使用
   - Canvas 渲染：提升性能（可选）

2. **请求优化**
   - 防抖搜索（debounce）
   - 批量请求合并
   - 数据预加载

3. **状态管理**
   - localStorage 持久化
   - 内存缓存
   - 状态同步

---

## 十、安全考虑

### 10.1 数据安全

- SQL 注入防护（SQLAlchemy ORM）
- XSS 防护（输入验证、转义）
- CSRF 防护（Token 验证）

### 10.2 接口安全

- 请求速率限制
- API 密钥认证（智谱 GLM）
- 日志记录和监控

### 10.3 数据隐私

- 敏感数据加密
- 访问权限控制
- 审计日志

---

## 十一、未来规划

### 短期目标（1-3 个月）

- [ ] 完善自适应测试算法
- [ ] 增加用户学习路径推荐
- [ ] 优化图谱渲染性能
- [ ] 添加移动端适配

### 中期目标（3-6 个月）

- [ ] 引入 Neo4j 图数据库
- [ ] 实现题目去重算法
- [ ] 添加用户权限管理
- [ ] 开发移动 App

### 长期目标（6-12 个月）

- [ ] AI 个性化学习助手
- [ ] 虚拟实验环境
- [ ] 多语言支持
- [ ] 大数据分析平台

---

## 十二、问题与解决方案

### 已解决问题

1. **图谱页面空白**
   - 问题：默认折叠导致节点不可见
   - 解决：自动展开 level 0 节点

2. **组卷页面 422 错误**
   - 问题：接口不存在，被动态路由捕获
   - 解决：在 exams.py 中添加接口，确保路由顺序

3. **N+1 查询性能问题**
   - 问题：每个节点都查询数据库
   - 解决：一次性加载所有节点，内存中构建关系

4. **前端字段映射错误**
   - 问题：后端返回 items，前端期望 data
   - 解决：统一返回格式为 {success, total, data}

### 已知问题

1. 真题覆盖率优化算法需要改进
2. 知识图谱在大数据量下性能待优化
3. 题目质量评分标准需要更精确

---

## 十三、技术债务

1. 部分代码缺少单元测试
2. 错误处理不够完善
3. 日志记录需要规范化
4. API 文档需要完善（Swagger/OpenAPI）

---

## 十四、贡献指南

### 开发流程

1. Fork 项目
2. 创建特性分支（`git checkout -b feature/AmazingFeature`）
3. 提交更改（`git commit -m 'Add some AmazingFeature'`）
4. 推送到分支（`git push origin feature/AmazingFeature`）
5. 开启 Pull Request

### 代码规范

- 遵循 PEP 8 Python 代码规范
- 函数和类需要文档字符串
- 使用类型注解
- 提交信息清晰明了

---

## 十五、联系与支持

- **项目地址**：/home/node/.openclaw/workspace/bio-ai-system
- **开发者**：雷丹
- **联系方式**：[待补充]
- **问题反馈**：[待补充]

---

**文档版本**：1.0
**最后更新**：2025-06-05
**维护者**：雷丹