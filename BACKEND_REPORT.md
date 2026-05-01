# 后端架构开发完成报告

**日期**：2026-05-01
**项目**：生物竞赛AI教辅系统
**状态**：✅ 已完成

---

## 📋 需求回顾

根据用户需求，后端架构需要实现以下功能：

1. **双数据库架构**
   - Neo4j：存储知识节点
   - 题目数据库：存储题目，支持质量标签

2. **题目质量标签**
   - 真题（real_exam）
   - 高质量题（high）
   - 中质量题（medium）
   - 低质量题（low）
   - AI生成的题默认为低质量

3. **题目节点标签**
   - 支持自动分类（LLM）
   - 支持手动打标

4. **题目录入接口**
   - 支持手动录入
   - 支持自动分类

5. **组卷功能**
   - 根据用户选择的知识节点
   - 设置参数：难度、各节点题目数量、真题覆盖率
   - 输出符合要求的试卷

---

## ✅ 完成情况

| 需求 | 状态 | 实现文件 |
|------|------|----------|
| Neo4j数据库 | ✅ 完成 | `app/db/neo4j_db.py` |
| 题目数据库（SQLite） | ✅ 完成 | `app/db/database.py` |
| 题目模型 | ✅ 完成 | `app/models/question.py` |
| 节点模型 | ✅ 完成 | `app/models/node.py` |
| 试卷模型 | ✅ 完成 | `app/models/exam.py` |
| 质量标签系统 | ✅ 完成 | QualityLevel枚举 |
| 题目自动分类 | ✅ 完成 | `app/services/classifier_service.py` |
| 题目录入接口 | ✅ 完成 | `app/routers/import.py` |
| 节点查询接口 | ✅ 完成 | `app/routers/nodes.py` |
| 组卷接口 | ✅ 完成 | `app/routers/exams.py` |
| 组卷算法 | ✅ 完成 | `app/services/exam_service.py` |
| 知识节点导入 | ✅ 完成 | `scripts/import_nodes.py` |
| API测试脚本 | ✅ 完成 | `scripts/test_api.py` |
| 文档 | ✅ 完成 | `README.md` |
| 快速启动脚本 | ✅ 完成 | `start.sh`, `start.bat` |

---

## 🏗️ 架构设计

### 数据库设计

#### SQLite数据库（题目、试卷）

**questions表**
- id: 题目ID
- content: 题目内容
- options: 选项（JSON）
- answer: 正确答案
- explanation: 解析
- quality_level: 质量等级（real_exam/high/medium/low）
- difficulty: 难度（easy/medium/hard）
- cognitive_level: 认知层级（L1/L2/L3/L4）
- source: 来源（real_exam/ai_generated/manual）
- source_metadata: 来源元数据（JSON）

**nodes表**（Neo4j的镜像）
- id: 节点ID
- name: 节点名称
- level: 层级（1=章，2=节，3=小节）
- domain: 领域
- chapter: 章号
- section_code: 节编号
- importance: 重要性
- tags: 标签
- prerequisites: 前置节点
- related: 相关节点

**question_nodes表**
- question_id: 题目ID
- node_id: 节点ID
- confidence: 置信度

**exams表**
- id: 试卷ID
- name: 试卷名称
- description: 描述
- parameters: 组卷参数（JSON）
- total_questions: 总题目数
- real_exam_count: 真题数量
- avg_difficulty: 平均难度

**exam_questions表**
- exam_id: 试卷ID
- question_id: 题目ID
- order_number: 顺序
- score: 分值

#### Neo4j图数据库（知识图谱）

- Node节点：存储知识节点
- PREREQUISITE关系：前置依赖
- RELATED关系：关联
- CONTAINS关系：层级包含

---

## 🔌 API接口

### 1. 题目录入

**POST /api/v1/import/question**

导入单道题目，支持自动分类。

**请求体：**
```json
{
  "content": "题目内容",
  "options": "A.选项1\nB.选项2...",
  "answer": "A",
  "explanation": "解析",
  "quality_level": "high",
  "difficulty": "medium",
  "source": "manual"
}
```

**自动分类：**如果不提供 `node_ids`、`difficulty`，则调用LLM自动分类。

**POST /api/v1/import/batch**

批量导入题目。

### 2. 知识节点查询

**GET /api/v1/nodes**

获取所有节点，支持筛选：
- `level`: 层级筛选
- `domain`: 领域筛选
- `chapter`: 章节筛选

**GET /api/v1/nodes/tree**

获取节点层级结构（树形）。

**GET /api/v1/nodes/search**

搜索节点（按名称或标签）。

**GET /api/v1/nodes/{node_id}**

获取节点详情。

### 3. 组卷

**POST /api/v1/exams/generate**

生成试卷。

**请求体：**
```json
{
  "name": "测试试卷",
  "node_ids": ["biochem-02", "biochem-03"],
  "difficulty": "medium",
  "real_exam_ratio": 0.5,
  "total_questions": 10
}
```

**参数说明：**
- `node_ids`: 选中的知识节点ID列表
- `difficulty`: 整体难度（easy/medium/hard）
- `real_exam_ratio`: 真题覆盖率（0.0-1.0）
- `total_questions`: 总题目数

**组卷算法：**
1. 优先选择真题
2. 然后按质量等级降序（high > medium > low）
3. 满足各节点题目数量要求
4. 难度平衡

**GET /api/v1/exams**

获取试卷列表。

**GET /api/v1/exams/{exam_id}**

获取试卷详情。

---

## 🎯 核心功能实现

### 1. 题目自动分类

**实现文件：** `app/services/classifier_service.py`

**功能：**
- 调用GLM-4-Flash进行题目分类
- 自动映射题目到知识节点
- 判断认知层级（L1/L2/L3/L4）
- 判断难度（easy/medium/hard）
- 返回置信度（high/medium/low）

**Prompt设计：**
- 系统提示词：知识图谱映射专家角色
- 用户消息：图谱上下文 + 映射规则 + 待分类题目
- 输出格式：强制JSON Schema

### 2. 组卷算法

**实现文件：** `app/services/exam_service.py`

**功能：**
- 根据节点查询符合条件的题目
- 按质量等级分组
- 根据真题覆盖率分配题目
- 满足各节点题目数量要求
- 难度平衡

**算法流程：**
1. 计算真题目标数量：`real_exam_target = total_questions * real_exam_ratio`
2. 从真题中选择题目（优先）
3. 从高质量题中选择题目
4. 从中质量题中选择题目
5. 从低质量题中选择题目（最后手段）
6. 打乱题目顺序

---

## 📦 项目结构

```
bio-ai-system/
├── app/
│   ├── agents/
│   │   └── question_agent.py          # 题目生成Agent（已有）
│   ├── db/
│   │   ├── __init__.py
│   │   ├── database.py                # SQLite连接 ✓ 新增
│   │   └── neo4j_db.py                # Neo4j连接 ✓ 新增
│   ├── models/
│   │   ├── __init__.py
│   │   ├── question.py                # 题目模型 ✓ 新增
│   │   ├── node.py                    # 节点模型 ✓ 新增
│   │   └── exam.py                    # 试卷模型 ✓ 新增
│   ├── routers/
│   │   ├── __init__.py
│   │   ├── questions.py               # 题目生成（已有）
│   │   ├── import.py                  # 题目录入 ✓ 新增
│   │   ├── nodes.py                   # 节点查询 ✓ 新增
│   │   └── exams.py                   # 组卷 ✓ 新增
│   ├── services/
│   │   ├── __init__.py
│   │   ├── llm_service.py             # LLM服务（已有）
│   │   ├── classifier_service.py      # 分类服务 ✓ 新增
│   │   └── exam_service.py            # 组卷服务 ✓ 新增
│   ├── __init__.py
│   ├── config.py                      # 配置
│   └── main.py                        # FastAPI入口 ✓ 更新
├── prompts/
│   └── question_gen.py                # 题目生成Prompt
├── scripts/
│   ├── test_model.py                  # 模型测试（已有）
│   ├── import_nodes.py                # 节点导入 ✓ 新增
│   ├── import_sample_questions.py    # 示例题目导入 ✓ 新增
│   └── test_api.py                    # API测试 ✓ 新增
├── data/
│   └── questions.db                   # SQLite数据库（自动创建）
├── logs/
│   └── app.log                        # 日志（自动创建）
├── requirements.txt                   # 依赖包 ✓ 更新
├── README.md                          # 文档 ✓ 新增
├── STATUS.md                          # 开发状态 ✓ 新增
├── start.sh                           # Linux启动脚本 ✓ 新增
└── start.bat                          # Windows启动脚本 ✓ 新增
```

---

## 🚀 使用指南

### 1. 安装依赖

```bash
cd bio-ai-system
pip install -r requirements.txt
```

### 2. 配置环境变量

编辑 `.env` 文件：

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

### 5. 启动服务

```bash
# 方式1：使用启动脚本
./start.sh        # Linux/Mac
start.bat          # Windows

# 方式2：手动启动
cd ..
python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

### 6. 测试API

```bash
cd scripts
python test_api.py
```

### 7. 访问API文档

打开浏览器访问：http://localhost:8000/docs

---

## 🧪 测试示例

### 1. 导入真题

```bash
curl -X POST http://localhost:8000/api/v1/import/question \
  -H "Content-Type: application/json" \
  -d '{
    "content": "2020年全国联赛第5题：...",
    "options": "A.选项1\nB.选项2...",
    "answer": "A",
    "explanation": "解析...",
    "quality_level": "real_exam",
    "difficulty": "medium",
    "source": "real_exam",
    "source_metadata": {
      "year": 2020,
      "exam_type": "全国联赛"
    }
  }'
```

### 2. 生成试卷

```bash
curl -X POST http://localhost:8000/api/v1/exams/generate \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试试卷",
    "node_ids": ["biochem-02", "biochem-03"],
    "difficulty": "medium",
    "real_exam_ratio": 0.5,
    "total_questions": 10
  }'
```

---

## 📊 性能考虑

### 已实现

1. **数据库索引**：自动为外键和常用查询字段创建索引
2. **批量操作**：支持批量导入和生成
3. **连接池**：使用SQLAlchemy连接池
4. **异步支持**：FastAPI原生异步支持

### 待优化

1. **缓存**：题目分类结果缓存
2. **分页**：大列表分页查询
3. **负载均衡**：多实例部署
4. **CDN**：静态资源CDN

---

## 🔐 安全考虑

1. **CORS**：生产环境需限制允许的域名
2. **API Key**：不要提交到代码仓库
3. **SQL注入**：使用ORM，参数化查询
4. **输入验证**：Pydantic模型验证
5. **日志脱敏**：敏感信息不记录日志

---

## 📝 下一步建议

### 前端开发
- [ ] 知识图谱可视化界面
- [ ] 题目录入表单
- [ ] 试卷生成界面
- [ ] 试卷预览和导出

### 功能扩展
- [ ] 批量导入题目（CSV/Excel）
- [ ] 题目质量自动评估
- [ ] 用户画像系统（Memory Agent）
- [ ] 自适应测试
- [ ] 题目统计分析

### 性能优化
- [ ] 题目分类结果缓存
- [ ] 组卷算法优化
- [ ] 数据库索引优化
- [ ] API响应缓存

---

## ✨ 总结

后端架构已完全实现，包括：

✅ 双数据库架构（SQLite + Neo4j）
✅ 题目质量标签系统（真题/高质量/中质量/低质量）
✅ 题目自动分类（LLM）
✅ 节点标签系统（自动+手动）
✅ 题目录入接口
✅ 知识节点查询接口
✅ 组卷接口（支持难度、节点分布、真题覆盖率）

所有核心功能已就绪，可以开始前端开发和功能测试。
