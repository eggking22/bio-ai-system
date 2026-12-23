# 题库迁移与数据库交付说明

## 已实现

- /question-bank：284 道迁移判断题，难度、状态、来源组合筛选，字面关键词搜索，查看答案与解析。
- /graph：沿用知识图谱交互并显示迁移题目的关联；两页共用导航栏和原系统浅灰蓝/白色卡片配色。
- 71 道旧选择题改写为 284 道单句判断题，全部 pending、L0。保留难度、来源、原解析、时间和节点挂载。
- 旧库的 124 条关联映射为 496 条直接挂载；1896 个节点及 2078 条关系已经持久化。
- 原库只读。原题存于 legacy-questions.json；新旧对应关系见 question-migration-map.json。
- 每个选项使用显式逐题改写模板；否定题干已区别处理。5 条多分句草稿做了单目标改写，记录在 question-migration-issues.json。
- **答案是旧题键值转换后的待审核答案，不代表学科正确性已验证**。旧题本身有疑似题干/答案错误，全部等待人工审核；不会继承旧库 approved 状态。
- 旧分区表为空，无分区数据可搬迁；本次未迁移旧试卷、审核日志或学生记录。
- 题库初始化调用类型化迁移消息，题目及关联在同一事务内写入；重复启动不重复插入。
- 5 条本轮文字修正仅在 ID、旧文本完全一致、pending 且未修改时应用，避免覆盖用户审核或编辑。

## 数据库与对象

相对于项目根目录为 data/question-bank.db 与 data/student-learning.db；启动工作目录为 backend。
题库拥有 nodes / questions 等内容表；学习库拥有 students 和各学习记录表。

| 表 | 领域对象 |
| --- | --- |
| questions | Question / QuestionContent / QuestionBody |
| nodes | Node / NodeLevel / NodeId；GraphNode 为图谱 DTO |
| question_nodes | QuestionNode |
| partitions | Partition |
| question_partitions | QuestionPartition |
| review_logs | ReviewLog |
| exams | Exam |
| exam_questions | ExamQuestion |
| students | Student（复用 AccountId） |
| answer_records | AnswerRecord |
| node_masteries | NodeMastery |
| diagnostic_sessions | DiagnosticSession |
| wrongbook_items | WrongBookItem |
| node_relations | NodeRelation；GraphLink 为图谱 DTO |

students 是学习侧资料，并不是第二套登录账户；id 与账户服务的 AccountId 对齐。
学习库的 question_id / node_id 是跨库逻辑引用，不能声明跨 SQLite 文件的外键；将来的业务消息需先验证内容引用。
学生相关表在同一学习库，学生引用有外键；题库内题目、节点、试卷、分区关联均有外键及必要的联合唯一约束。
DiagnosticSession / PracticeSessionId 使用 VARCHAR，Long 标识使用 INTEGER；应用显式传入 ID，不依赖自增。

## 基础设施

services/system/database 是本次按要求新增的系统目录，集中连接池、事务、配置、JDBC 资源管理与初始化协调。
DatabaseSession.resource 管理 Hikari 池生命周期；transaction 管理连接借用、提交、失败/取消回滚和关闭归还。
SQLite 池大小设为 1，避免本机写事务争锁；PostgreSQL 默认池大小 4。
JdbcSupport 只供 Table 层使用；SQL private val 就近存于所属 Table / TableInitializer。
业务 API 仅调用公开 Table 方法。Main 仅解析请求、分派消息并提供事务边界。
迁移 JSON 在 SeedData.load 中、开启事务之前解析；AI、检索和文档解析均未加入事务。

以下边界必须继续保持：
- 保存题目 + question_nodes / question_partitions：题库单事务（迁移已实现；通用保存 API 未实现）。
- 审核题目 + review_logs：题库单事务（未实现）。
- 创建试卷 + exam_questions：题库单事务（未实现）。
- 答题 + node_masteries + wrongbook_items：学习库单事务（未实现）。
- 两个池之间没有分布式事务，不能嵌套两个 transaction 来宣称跨库原子性。

## API 契约

POST /api/listquestions：

```json
{"difficulty":null,"status":"pending","source":null,"search":"血糖"}
```

响应为 {"questions": Question[]}，直接采用现有 Scala Question 编解码。
difficulty：easy / medium / hard；status：pending / approved / rejected；source：manual / real_exam / ai_generated。
null 表示不限制；多个条件取交集；search 对 statement 做不区分大小写的字面子串匹配，不解释 SQL 通配符。
ID 按现有类型编码为 {"value":数字}；认知层级 JSON 为 "l0"；answer 是 Boolean。
前端契约见 objects/questions/Question.ts；消息与后端统一去 Message 后缀并转小写推导路由名。
非法枚举/缺少 search 返回 HTTP 400；空结果返回空数组。现阶段数据量小，全量读取后过滤，尚无分页。
GET /health 通过 HealthMessage / HealthTable 分别查询两个数据库，成功返回 {"status":"ok"}。
图谱 API 保持不变。

## SQLite 特有部分与 PostgreSQL 迁移

SQLite 特有配置只在 DatabaseSession.resource 中按 JDBC URL 分支启用：
foreign_keys=true、journal_mode=WAL、busy_timeout=5000（sqlite-jdbc 属性，对每个新连接生效）。
其他业务 SQL 使用普通 CREATE / SELECT / INSERT / UPDATE / WHERE NOT EXISTS；无 INSERT OR IGNORE/REPLACE、专用日期函数或自增逻辑。
JSON 列使用 TEXT，仅 Table 映射负责序列化，领域层仍为 List / Option / Boolean。
标准 TIMESTAMP 通过 JDBC Timestamp 读写，Instant 为 UTC 业务时间；PostgreSQL 部署需固定会话时区并验证往返。

切换 PostgreSQL：
1. backend/build.sbt 增加 PostgreSQL JDBC 驱动依赖。
2. 设置 QUESTION_BANK_JDBC_URL / USERNAME / PASSWORD / DRIVER 和 STUDENT_LEARNING 对应变量；
   DRIVER 改为 org.postgresql.Driver。DatabaseConfig 提供这些配置入口。
3. DatabaseSession.scala 已按 URL 跳过 SQLite 属性；可调整连接池大小。
4. 对各 TableInitializer 执行 PostgreSQL 初始化测试并迁移数据；Long ID 若超过 32 位需把 INTEGER 显式升级为 BIGINT。
5. 幂等导入当前使用先查询/WHERE NOT EXISTS，在 PostgreSQL 多实例同时启动时需串行运行初始化或补少量冲突处理方言。
6. PostgreSQL 尚未实测；不能声称已经完全兼容。业务 Message、路由、领域类型无需因换驱动而重写。

## 当前未实现

完整注册登录与鉴权、通用题目新增编辑删除、审核提交及日志写入、分区编辑、试卷生成保存、学生答题判分、掌握度更新、诊断流程、错题本维护。
对应已建立的 Table 有真实类型签名和初始化；尚未实现的 insert 明确抛 UnsupportedOperationException。
这些写入接口未对前端注册。当前题库管理页面只读，不提供“点击但不生效”的管理按钮。
没有 AI 调用、教材检索或文件解析服务的完整业务实现。
未迁移先前 backend/data/bio-ai.db 的用户自定义数据；旧文件保留，新库从迁移资源初始化。

## 验证与启动

已验证 Scala 编译、前端构建、DatabaseSmoke、GraphSmoke、真实 HTTP 题库读取与双库健康检查；
浏览器验证列表、组合筛选、关键词搜索和空结果。测试用隔离临时库，开发库无测试题。

frontend：npm ci；npm run build。
backend：sbt run。
检查：sbt "Test / runMain DatabaseSmoke" "Test / runMain GraphSmoke"。

## 新增和修改的文件

新增 system/database/{DatabaseConfig,DatabaseSession,JdbcSupport,DatabaseInitializer,SeedData}.scala，
system/api/HealthMessage.scala、system/tables/HealthTable/HealthTable.scala、
accounts/objects/Student.scala、questions/objects/LegacyStatementCorrection.scala、
questions/api/{ListQuestionsMessage,ImportLegacyQuestionsMessage}.scala。
修改 system/utils/Main.scala，旧 utils 下三个数据库基础设施文件仅留迁移说明，避免双实现。
修改 QuestionTable/Initializer、NodeTableInitializer、NodeRelationTableInitializer、QuestionNodeTable。
新增或完善下列表模块（每项包含 Table.scala 和 TableInitializer.scala）：
- services/questions/tables/PartitionTable/
- services/questions/tables/QuestionPartitionTable/
- services/review/tables/ReviewLogTable/
- services/exams/tables/ExamTable/
- services/exams/tables/ExamQuestionTable/
- services/accounts/tables/StudentTable/
- services/learning/tables/AnswerRecordTable/
- services/learning/tables/NodeMasteryTable/
- services/learning/tables/DiagnosticSessionTable/
- services/learning/tables/WrongBookItemTable/
修改 questions/routes/QuestionsRoutes.scala、backend/build.sbt。
新增迁移资源 migrated-questions.json、migrated-question-nodes.json、migration-corrections.json；
保留已迁移的 knowledge-nodes.json / knowledge-links.json。
新增 backend/scripts/prepare_legacy_questions.py：仅只读提取旧库并生成审核资源，不写业务数据库。
新增 frontend/components/ui/Navigation.tsx、pages/QuestionBankPage/index.tsx、
objects/questions/Question.ts、apis/questions/ListQuestionsMessage.ts。
修改 frontend/main.tsx、pages/KnowledgeGraphPage/index.tsx 和 .gitignore。
新增 DatabaseSmoke.scala，更新 GraphSmoke.scala。
文档：本文件、原题归档、迁移映射、迁移问题记录；README 和图谱说明更新。

