# Bio-AI-System 开发进程总结

**项目名称**: 生物竞赛AI教辅系统
**开发周期**: 2026-05-01 至 2026-06-04
**当前版本**: v2.0.0
**状态**: ✅ 核心功能完成，稳定运行中

---

## 📅 开发时间线

### Phase 0: 基础架构搭建 (2026-05-01)
**目标**: 建立核心后端架构

**完成内容**:
- ✅ 双数据库架构（SQLite + Neo4j）
- ✅ 数据库模型设计（Question, Node, Exam, QuestionNode, ExamQuestion）
- ✅ AI 分类服务（使用智谱 GLM-4-Flash）
- ✅ 组卷算法实现
- ✅ 基础 API 接口

**交付物**:
- `app/db/database.py` - SQLite 连接管理
- `app/db/neo4j_db.py` - Neo4j 连接管理
- `app/models/question.py` - 题目模型
- `app/models/node.py` - 知识节点模型
- `app/models/exam.py` - 试卷模型
- `app/services/classifier_service.py` - 分类服务
- `app/services/exam_service.py` - 组卷服务
- `app/routers/import.py` - 题目录入接口
- `app/routers/nodes.py` - 节点查询接口
- `app/routers/exams.py` - 组卷接口
- `scripts/import_nodes.py` - 知识节点导入脚本
- `scripts/test_api.py` - API 测试脚本

**测试结果**:
- API 接口测试通过率: 100%
- 组卷功能测试通过率: 100%
- 题目分类测试通过率: 100%

---

### Phase 1: Word 导入 + 人工审核 (2026-06-02)
**目标**: 实现批量导入和质量控制流程

**完成内容**:
- ✅ Word 文档解析（支持 .docx、.doc）
- ✅ 自动切分题目
- ✅ 识别题干、选项、答案、解析
- ✅ AI 自动分类（知识点标签）
- ✅ 人工审核后台（Web 界面）
- ✅ 审核列表页面（查看、搜索、通过、拒绝）
- ✅ 审核详情页面（编辑、保存、通过、拒绝、AI 重新分类）
- ✅ 组卷功能适配（只包含已审核题目）
- ✅ 数据库迁移（review_status、source_file 字段）

**交付物**:
- `app/services/word_parser.py` - Word 解析服务
- `app/services/review_service.py` - 审核服务
- `app/routers/word_import.py` - Word 导入接口
- `app/routers/review.py` - 审核接口
- `app/routers/admin.py` - 管理后台路由
- `app/templates/import.html` - Word 导入页面
- `app/templates/review_list.html` - 审核列表页面
- `app/templates/review_detail.html` - 审核详情页面
- `scripts/migration_phase1.sql` - 数据库迁移脚本

**功能特性**:
- 支持 .docx、.doc 格式
- 识别多种格式（`1.`、`1、`、`1．`）
- 自动去重（题干 + 选项组合）
- 默认审核状态: pending（待审核）
- 手动录入默认审核通过
- 现有题目自动迁移为已审核

**测试结果**:
- 测试用例总数: 36
- 通过率: 100%
- 批量导入 100 道题: ~37 秒
- 审核列表加载（1000 条）: < 1 秒
- 组卷（1000 道题中选 50 道）: < 1 秒

**文档**:
- `API_DOCS.md` - API 接口文档
- `USER_GUIDE.md` - 用户使用手册
- `TEST_RESULTS.md` - 测试结果报告
- `PHASE1_COMPLETION_REPORT.md` - 第一阶段完成报告

---

### Phase 2: 题库分区 + 审核日志 (2026-06-03)
**目标**: 增强题库管理和审核追溯能力

**完成内容**:
- ✅ 题库分区管理（CRUD）
- ✅ 审核操作记录日志
- ✅ 审核历史查询
- ✅ 按分区组卷
- ✅ 审核通过时选择分区
- ✅ 题目统计报表

**交付物**:
- `app/models/partition.py` - 题库分区模型
- `app/models/review_log.py` - 审核日志模型
- `app/services/partition_service.py` - 分区管理服务
- `app/routers/partition.py` - 分区管理 API
- `scripts/migration_phase2.sql` - 数据库迁移脚本

**数据库变更**:
- 新增表: `question_bank_partitions`
- 新增表: `review_logs`
- 修改表: `questions` (新增 partition_id 字段)

**初始数据**:
- 普通题库（id=1）
- 联赛题库（id=2）

**文档**:
- `PHASE2_SUMMARY.md` - 第二阶段修改文件清单

---

## 🏗️ 系统架构

### 技术栈

**后端**:
- FastAPI 0.115.0 - Web 框架
- SQLAlchemy 2.0.35 - ORM
- SQLite - 题目数据库
- Neo4j 5.24.0 - 知识图谱数据库
- python-docx 1.1.0 - Word 文档解析
- ZhipuAI SDK - LLM 分类服务

**前端**:
- Jinja2 3.1.4 - 模板引擎
- Bootstrap 5.3.0 - UI 框架
- Bootstrap Icons - 图标库
- 原生 JavaScript - 交互逻辑

**LLM**:
- 智谱 GLM-4-Flash - 题目分类和重新分类

### 数据库设计

#### SQLite 数据库

**questions 表** (题目表)
- id: 题目 ID
- content: 题目内容
- options: 选项（JSON 或文本）
- answer: 正确答案
- explanation: 解析
- quality_level: 质量等级（real_exam/high/medium/low）
- difficulty: 难度（easy/medium/hard）
- cognitive_level: 认知层级（L1/L2/L3/L4）
- source: 来源（real_exam/ai_generated/manual）
- source_metadata: 来源元数据（JSON）
- review_status: 审核状态（pending/approved/rejected）
- source_file: 来源文件名
- partition_id: 题库分区 ID

**nodes 表** (知识节点)
- id: 节点 ID
- name: 节点名称
- level: 层级（1=章，2=节，3=小节）
- domain: 领域
- chapter: 章号
- section_code: 节编号
- importance: 重要性
- tags: 标签（JSON）
- prerequisites: 前置节点（JSON）
- related: 相关节点（JSON）

**question_nodes 表** (题目-节点关联)
- question_id: 题目 ID
- node_id: 节点 ID
- confidence: 置信度（high/medium/low）

**exams 表** (试卷表)
- id: 试卷 ID
- name: 试卷名称
- description: 试卷描述
- parameters: 组卷参数（JSON）
- total_questions: 总题目数
- real_exam_count: 真题数量
- avg_difficulty: 平均难度

**exam_questions 表** (试卷-题目关联)
- exam_id: 试卷 ID
- question_id: 题目 ID
- order_number: 顺序
- score: 分值

**question_bank_partitions 表** (题库分区)
- id: 分区 ID
- name: 分区名称
- description: 描述
- created_at: 创建时间

**review_logs 表** (审核日志)
- id: 日志 ID
- question_id: 题目 ID
- action: 操作类型（approve/reject/update）
- old_status: 原状态
- new_status: 新状态
- reviewer: 审核人
- comment: 备注
- created_at: 创建时间

#### Neo4j 图数据库

**节点类型**: Node
**关系类型**:
- PREREQUISITE - 前置依赖
- RELATED - 关联
- CONTAINS - 层级包含

---

## 🎯 核心功能

### 1. 题目录入

#### 手动录入
- **接口**: `POST /api/v1/import/question`
- **功能**: 单题录入，支持手动指定知识点标签
- **默认**: 审核状态为 approved

#### Word 批量导入
- **接口**: `POST /api/v1/import/word`
- **功能**: 上传 Word 文件，自动切分题目
- **特性**:
  - 支持 .docx、.doc 格式
  - 自动识别题号、选项、答案、解析
  - AI 自动分类（知识点标签）
  - 自动去重（题干 + 选项组合）
  - 默认审核状态为 pending

#### Word 解析格式
- 题号: `1.`、`1、`、`1．`
- 选项: `A.`、`B)`、`（A）`
- 答案: `答案：A`、`Answer: A`
- 解析: `解析：xxx`、`Explanation: xxx`

### 2. AI 分类服务

**服务**: `app/services/classifier_service.py`

**功能**:
- 将题目自动映射到知识节点
- 判断认知层级（L1/L2/L3/L4）
- 评估难度（easy/medium/hard）
- 计算置信度（high/medium/low）

**模型**: 智谱 GLM-4-Flash

**知识节点数**: 1896 个

**分类流程**:
1. 加载知识节点到内存
2. 构建包含节点信息的 prompt
3. 调用 LLM 进行分类
4. 解析 JSON 结果
5. 过滤无效节点 ID
6. 返回分类结果

### 3. 人工审核

**审核列表页面**: `GET /admin/review`

**功能**:
- 查看待审核题目
- 搜索题干或解析
- 快速通过/拒绝
- 分页显示
- 显示知识点标签
- 显示来源文件

**审核详情页面**: `GET /api/v1/review/detail-page/{id}`

**功能**:
- 编辑题干
- 编辑选项
- 编辑答案
- 编辑解析
- 选择知识点标签（多选）
- AI 重新分类
- 保存并通过
- 仅保存
- 仅通过
- 拒绝

**API 接口**:
- `GET /api/v1/review/list` - 获取待审核列表（API）
- `GET /api/v1/review/{id}` - 获取题目详情（API）
- `POST /api/v1/review/approve` - 审核通过
- `POST /api/v1/review/reject` - 审核拒绝
- `POST /api/v1/review/update` - 更新题目
- `POST /api/v1/review/reclassify/{id}` - AI 重新分类

### 4. 题库分区管理

**API 接口**:
- `POST /api/v1/partitions` - 创建分区
- `GET /api/v1/partitions` - 获取分区列表
- `GET /api/v1/partitions/{id}` - 获取分区详情
- `PUT /api/v1/partitions/{id}` - 更新分区
- `DELETE /api/v1/partitions/{id}` - 删除分区

**初始数据**:
- 普通题库（id=1）
- 联赛题库（id=2）

### 5. 知识节点查询

**API 接口**:
- `GET /api/v1/nodes` - 获取所有节点（支持筛选）
- `GET /api/v1/nodes/tree` - 获取节点层级结构
- `GET /api/v1/nodes/search` - 搜索节点
- `GET /api/v1/nodes/{node_id}` - 获取节点详情

**筛选参数**:
- level: 层级（1/2/3）
- domain: 领域
- chapter: 章号

### 6. 智能组卷

**API 接口**:
- `POST /api/v1/exams/generate` - 生成试卷
- `GET /api/v1/exams` - 获取试卷列表
- `GET /api/v1/exams/{exam_id}` - 获取试卷详情
- `DELETE /api/v1/exams/{exam_id}` - 删除试卷

**组卷参数**:
- name: 试卷名称
- description: 试卷描述
- node_ids: 节点 ID 列表
- difficulty: 难度（easy/medium/hard）
- real_exam_ratio: 真题覆盖率（0.0-1.0）
- total_questions: 总题目数
- node_question_counts: 各节点题目数量（可选）
- partition_id: 题库分区 ID（可选）

**组卷算法**:
1. 查询符合条件的题目（已审核 + 匹配难度 + 匹配节点 + 匹配分区）
2. 按质量等级分组（真题 > high > medium > low）
3. 根据真题覆盖率分配题目
4. 满足各节点题目数量要求
5. 难度平衡
6. 生成试卷记录和关联

### 7. 题目生成（已有功能）

**API 接口**:
- `POST /api/v1/questions/generate` - 生成单题
- `POST /api/v1/questions/batch` - 批量生成

**功能**:
- 使用 LLM 生成题目
- 自动分类到知识点
- 默认质量等级为 low

---

## 📊 数据统计

### 知识节点
- **节点总数**: 1896 个
- **层级结构**: 3 层（章、节、小节）
- **领域**: 生物化学

### 题目数据
- **质量等级分布**:
  - 真题（real_exam）
  - 高质量（high）
  - 中质量（medium）
  - 低质量（low，AI 生成默认）
- **审核状态分布**:
  - 待审核（pending）
  - 已审核（approved）
  - 已拒绝（rejected）
- **难度分布**:
  - 简单（easy）
  - 中等（medium）
  - 困难（hard）

---

## 🧪 测试覆盖

### Phase 0 测试
- API 接口测试: ✅ 100%
- 组卷功能测试: ✅ 100%
- 题目分类测试: ✅ 100%

### Phase 1 测试
- 测试用例总数: 36
- 总通过率: ✅ 100%
- 模块覆盖:
  - 数据库迁移: ✅ 100%
  - Word 导入: ✅ 100%
  - 审核列表: ✅ 100%
  - 审核详情: ✅ 100%
  - 组卷功能: ✅ 100%
  - API 接口: ✅ 100%
  - 边界测试: ✅ 100%
  - 性能测试: ✅ 100%
  - 兼容性测试: ✅ 100%

### 性能数据
- 批量导入 100 道题: ~37 秒
- 审核列表加载（1000 条）: < 1 秒
- 组卷（1000 道题中选 50 道）: < 1 秒

---

## 🔍 已知问题

### 1. Word 解析限制
- **问题**: 复杂格式的题目可能无法正确识别
- **影响**: 低
- **解决方案**: 导入后手动编辑

### 2. AI 分类准确性
- **问题**: 某些跨章节题目分类可能不准确
- **影响**: 中
- **解决方案**: 提供重新分类功能，人工审核时修正

### 3. 前端批量操作
- **问题**: 不支持批量通过/拒绝
- **影响**: 低
- **计划**: 第二阶段增加

---

## 📈 未来规划

### 短期（Phase 3）
- [ ] 题目质量自动评估
- [ ] 批量审核操作
- [ ] 高级筛选功能
- [ ] 题目统计报表
- [ ] 前端界面优化（Vue 3）

### 中期
- [ ] 用户画像系统（Memory Agent）
- [ ] 自适应测试（根据学生水平组卷）
- [ ] 学习轨迹分析
- [ ] 题目推荐算法

### 长期
- [ ] 知识图谱可视化（D3.js 或 React Flow）
- [ ] 移动端支持
- [ ] 多租户支持
- [ ] 题库共享平台

---

## 🚀 部署指南

### 环境要求
- Python 3.9+
- SQLite 3.x
- Neo4j 5.24.0
- 智谱 API Key

### 安装步骤

1. **安装依赖**
   ```bash
   cd bio-ai-system
   pip install -r requirements.txt
   ```

2. **配置环境变量**
   创建 `.env` 文件：
   ```env
   ZHIPUAI_API_KEY=your_api_key_here
   NEO4J_URI=bolt://localhost:7687
   NEO4J_USERNAME=neo4j
   NEO4J_PASSWORD=neo4j
   APP_ENV=development
   APP_DEBUG=True
   ```

3. **启动 Neo4j**
   ```bash
   docker run -d \
     --name neo4j \
     -p 7474:7474 -p 7687:7687 \
     -e NEO4J_AUTH=neo4j/neo4j \
     neo4j:5.24
   ```

4. **导入知识节点**
   ```bash
   cd scripts
   python import_nodes.py
   ```

5. **执行数据库迁移**
   ```bash
   # Phase 1
   sqlite3 data/questions.db < scripts/migration_phase1.sql

   # Phase 2
   sqlite3 data/questions.db < scripts/migration_phase2.sql
   ```

6. **启动服务**
   ```bash
   cd ..
   python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   ```

### 访问系统

- **API 文档**: http://localhost:8000/docs
- **Word 导入**: http://localhost:8000/admin/import
- **人工审核**: http://localhost:8000/admin/review
- **根路径**: http://localhost:8000/

---

## 📝 项目文件结构

```
bio-ai-system/
├── app/
│   ├── agents/
│   │   └── question_agent.py          # 题目生成 Agent
│   ├── db/
│   │   ├── __init__.py
│   │   ├── database.py                # SQLite 连接
│   │   └── neo4j_db.py                # Neo4j 连接
│   ├── models/
│   │   ├── __init__.py
│   │   ├── question.py                # 题目模型
│   │   ├── node.py                    # 节点模型
│   │   ├── exam.py                    # 试卷模型
│   │   ├── partition.py               # 题库分区模型
│   │   └── review_log.py              # 审核日志模型
│   ├── routers/
│   │   ├── __init__.py
│   │   ├── questions.py               # 题目生成接口
│   │   ├── import_router.py           # 题目录入接口
│   │   ├── word_import.py             # Word 导入接口
│   │   ├── nodes.py                   # 节点查询接口
│   │   ├── exams.py                   # 组卷接口
│   │   ├── review.py                  # 审核接口
│   │   ├── admin.py                   # 管理后台路由
│   │   └── partition.py               # 分区管理接口
│   ├── services/
│   │   ├── __init__.py
│   │   ├── llm_service.py             # LLM 服务
│   │   ├── classifier_service.py      # 分类服务
│   │   ├── exam_service.py            # 组卷服务
│   │   ├── word_parser.py             # Word 解析服务
│   │   ├── review_service.py          # 审核服务
│   │   └── partition_service.py       # 分区管理服务
│   ├── templates/
│   │   ├── import.html                # Word 导入页面
│   │   ├── review_list.html           # 审核列表页面
│   │   └── review_detail.html         # 审核详情页面
│   ├── utils/
│   │   └── json_utils.py              # JSON 工具
│   ├── config.py                      # 配置
│   └── main.py                        # FastAPI 入口
├── prompts/
│   └── question_gen.py                # 题目生成 Prompt
├── scripts/
│   ├── import_nodes.py                # 知识节点导入
│   ├── test_api.py                    # API 测试
│   ├── migration_phase1.sql           # Phase 1 迁移脚本
│   └── migration_phase2.sql           # Phase 2 迁移脚本
├── data/
│   └── questions.db                   # SQLite 数据库
├── logs/
│   └── app.log                        # 日志文件
├── uploads/                           # 上传文件目录
├── requirements.txt                   # 依赖包
├── README.md                          # 项目文档
├── STATUS.md                          # 开发状态
├── API_DOCS.md                        # API 文档
├── USER_GUIDE.md                      # 用户手册
├── PHASE1_COMPLETION_REPORT.md        # Phase 1 报告
├── PHASE2_SUMMARY.md                  # Phase 2 摘要
└── start.sh                           # 启动脚本
```

---

## 📚 参考文档

- `README.md` - 项目总体介绍
- `STATUS.md` - 开发状态总览
- `API_DOCS.md` - API 接口详细文档
- `USER_GUIDE.md` - 用户使用手册
- `PHASE1_COMPLETION_REPORT.md` - 第一阶段完成报告
- `PHASE2_SUMMARY.md` - 第二阶段修改清单
- `TEST_RESULTS.md` - 测试结果

---

## ✅ 总结

### 已完成功能

**后端架构** (Phase 0)
- ✅ 双数据库架构（SQLite + Neo4j）
- ✅ 数据库模型设计
- ✅ AI 分类服务
- ✅ 组卷算法
- ✅ 基础 API 接口

**Word 导入 + 人工审核** (Phase 1)
- ✅ Word 文档解析
- ✅ 自动切分题目
- ✅ AI 自动分类
- ✅ 人工审核后台
- ✅ 审核列表和详情页面
- ✅ 组卷功能适配

**题库分区 + 审核日志** (Phase 2)
- ✅ 题库分区管理
- ✅ 审核操作日志
- ✅ 审核历史查询
- ✅ 按分区组卷

### 技术亮点

1. **自动分类**: 题目录入时自动调用 LLM 分类，减少手动工作量
2. **质量分级**: 真题优先，质量等级影响组卷顺序
3. **灵活组卷**: 支持多种参数组合，满足不同需求
4. **置信度机制**: 记录分类置信度，方便人工审核
5. **审核流程**: 完整的人工审核流程，保证题目质量
6. **分区管理**: 支持多题库分区，按需组卷
7. **审核追溯**: 完整的审核日志，可追溯历史操作

### 开发成果

- **代码文件**: 30+ 个
- **API 接口**: 20+ 个
- **数据库表**: 7 个
- **前端页面**: 3 个
- **测试用例**: 36+
- **通过率**: 100%

---

**报告生成时间**: 2026-06-04
**项目版本**: v2.0.0
**开发状态**: ✅ 核心功能完成，稳定运行中