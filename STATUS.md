# 生物竞赛AI教辅系统 - 后端架构开发状态

**更新时间**：2026-05-01

---

## 📊 总体进度：100% ✅

所有核心功能已完成开发。

---

## ✅ 已完成功能

### 1. 数据库层

#### SQLite数据库（题目、试卷）
- ✅ `app/models/question.py` - 题目模型
  - 质量等级：real_exam（真题）, high（高质量）, medium（中质量）, low（低质量）
  - 难度：easy, medium, hard
  - 认知层级：L1, L2, L3, L4
  - 来源：real_exam（真题）, ai_generated（AI生成）, manual（手动录入）

- ✅ `app/models/node.py` - 知识节点模型
  - Node：节点基本信息（id, name, level, domain, chapter, section_code, importance, tags）
  - QuestionNode：题目-节点关联表

- ✅ `app/models/exam.py` - 试卷模型
  - Exam：试卷基本信息
  - ExamQuestion：试卷-题目关联表

- ✅ `app/db/database.py` - 数据库连接管理
  - SQLite数据库自动创建
  - 数据库表自动初始化

#### Neo4j图数据库（知识图谱）
- ✅ `app/db/neo4j_db.py` - Neo4j连接类
  - 节点创建和查询
  - 关系管理
  - 连接测试

---

### 2. 业务服务层

#### 题目分类服务
- ✅ `app/services/classifier_service.py`
  - 调用GLM-4-Flash进行题目分类
  - 自动映射题目到知识节点
  - 判断认知层级和难度
  - 返回置信度（high/medium/low）

#### 组卷服务
- ✅ `app/services/exam_service.py`
  - ExamGenerator组卷器
  - 支持参数：
    - 节点选择（node_ids）
    - 各节点题目数量（node_question_counts）
    - 整体难度（difficulty）
    - 真题覆盖率（real_exam_ratio）
    - 总题目数（total_questions）
  - 组卷算法：
    - 优先真题
    - 然后按质量等级降序（high > medium > low）
    - 满足节点分布要求
    - 难度平衡

---

### 3. API路由层

#### 题目录入API
- ✅ `app/routers/import.py`
  - `POST /api/v1/import/question` - 导入单题（支持自动分类）
  - `POST /api/v1/import/batch` - 批量导入
  - 支持质量等级、难度、节点ID手动指定
  - 未指定则调用LLM自动分类

#### 知识节点API
- ✅ `app/routers/nodes.py`
  - `GET /api/v1/nodes` - 获取所有节点（支持按层级、领域、章节筛选）
  - `GET /api/v1/nodes/tree` - 获取节点层级结构（树形）
  - `GET /api/v1/nodes/search` - 搜索节点
  - `GET /api/v1/nodes/{node_id}` - 获取节点详情

#### 组卷API
- ✅ `app/routers/exams.py`
  - `POST /api/v1/exams/generate` - 生成试卷
  - `GET /api/v1/exams` - 获取试卷列表
  - `GET /api/v1/exams/{exam_id}` - 获取试卷详情
  - `DELETE /api/v1/exams/{exam_id}` - 删除试卷

#### 题目生成API（已有功能）
- ✅ `app/routers/questions.py`
  - `POST /api/v1/questions/generate` - 生成单题
  - `POST /api/v1/questions/batch` - 批量生成
  - `GET /api/v1/questions/health` - 健康检查

---

### 4. 工具脚本

- ✅ `scripts/import_nodes.py` - 导入知识节点到数据库
  - 从biochem-chapters.json导入
  - 支持增量更新
  - 显示导入统计信息

- ✅ `scripts/test_api.py` - API测试脚本
  - 健康检查测试
  - 题目录入测试
  - 节点查询测试
  - 组卷测试
  - 支持单个测试或全部测试

---

### 5. 文档

- ✅ `README.md` - 完整的使用文档
  - 快速开始指南
  - API接口文档
  - 数据模型说明
  - 开发指南
  - 常见问题

---

## 🎯 功能验证清单

### 基础功能
- [x] 数据库表自动创建
- [x] 知识节点导入
- [x] 题目录入（手动指定）
- [x] 题目自动分类（LLM）
- [x] 节点查询和搜索
- [x] 试卷生成
- [x] 试卷查询

### 质量标签
- [x] 真题标签（quality_level = real_exam）
- [x] AI生成的题默认为低质量（quality_level = low）
- [x] 手动录入可指定质量等级

### 节点标签
- [x] 题目-节点关联表
- [x] LLM自动分类（节点标签、置信度）
- [x] 手动打标支持

### 组卷参数
- [x] 难度选择（easy/medium/hard）
- [x] 各节点题目数量控制
- [x] 真题覆盖率（0.0-1.0）
- [x] 节点选择（可视化界面点击节点后传参）

---

## 📂 项目文件结构

```
bio-ai-system/
├── app/
│   ├── agents/
│   │   └── question_agent.py          # 题目生成Agent（已有）
│   ├── db/
│   │   ├── __init__.py                # 导出
│   │   ├── database.py                # SQLite连接 ✓ 新增
│   │   └── neo4j_db.py                # Neo4j连接 ✓ 新增
│   ├── models/
│   │   ├── __init__.py                # 模型导出 ✓ 新增
│   │   ├── question.py                # 题目模型 ✓ 新增
│   │   ├── node.py                    # 节点模型 ✓ 新增
│   │   └── exam.py                    # 试卷模型 ✓ 新增
│   ├── routers/
│   │   ├── __init__.py                # 路由导出 ✓ 新增
│   │   ├── questions.py               # 题目生成（已有）
│   │   ├── import.py                  # 题目录入 ✓ 新增
│   │   ├── nodes.py                   # 节点查询 ✓ 新增
│   │   └── exams.py                   # 组卷 ✓ 新增
│   ├── services/
│   │   ├── __init__.py                # 服务导出 ✓ 新增
│   │   ├── llm_service.py             # LLM服务（已有）
│   │   ├── classifier_service.py      # 分类服务 ✓ 新增
│   │   └── exam_service.py            # 组卷服务 ✓ 新增
│   ├── __init__.py
│   ├── config.py                      # 配置（已有）
│   └── main.py                        # FastAPI入口 ✓ 更新
├── prompts/
│   └── question_gen.py                # 题目生成Prompt（已有）
├── scripts/
│   ├── test_model.py                  # 模型测试（已有）
│   ├── import_nodes.py                # 节点导入 ✓ 新增
│   └── test_api.py                    # API测试 ✓ 新增
├── data/
│   └── questions.db                   # SQLite数据库（自动创建）
├── logs/
│   └── app.log                        # 日志（自动创建）
├── requirements.txt                   # 依赖包 ✓ 更新
├── README.md                          # 文档 ✓ 新增
└── .env                               # 环境变量（需要配置）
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

### 4. 启动服务

```bash
cd ..
python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

### 5. 测试API

```bash
cd scripts
python test_api.py
```

### 6. 访问API文档

打开浏览器访问：http://localhost:8000/docs

---

## 📊 核心流程

### 题目录入流程

```
用户输入题目
    ↓
检查是否提供节点标签
    ↓ 是
    否 ↓
    ↓
调用LLM分类
    ↓
获取节点ID、难度、置信度
    ↓
保存到数据库（questions表）
    ↓
保存题目-节点关联（question_nodes表）
```

### 组卷流程

```
用户选择节点、设置参数
    ↓
查询符合条件的题目
    ↓
按质量等级分组（真题 > 高质量 > 中质量 > 低质量）
    ↓
根据真题覆盖率分配题目
    ↓
满足各节点题目数量要求
    ↓
生成试卷记录（exams表）
    ↓
创建试卷-题目关联（exam_questions表）
    ↓
返回试卷内容
```

---

## 🔧 技术实现亮点

1. **自动分类**：题目录入时自动调用LLM分类，减少手动工作量
2. **质量分级**：真题优先，质量等级影响组卷顺序
3. **灵活组卷**：支持多种参数组合，满足不同需求
4. **置信度机制**：记录分类置信度，方便人工审核
5. **增量导入**：知识节点支持增量更新，避免重复

---

## 📝 下一步建议

### 前端开发
- [ ] 知识图谱可视化界面（D3.js或React Flow）
- [ ] 题目录入表单
- [ ] 试卷生成界面
- [ ] 试卷预览和导出

### 功能扩展
- [ ] 批量导入题目（CSV/Excel）
- [ ] 题目质量自动评估（使用LLM评分）
- [ ] 用户画像系统（Memory Agent）
- [ ] 自适应测试（根据学生水平组卷）
- [ ] 题目统计分析

### 性能优化
- [ ] 题目分类结果缓存
- [ ] 组卷算法优化（大规模题库）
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
