# 架构与类型审核

范围：教师端与学生端共用后端、数据库及连接/事务机制。accounts 管理身份，learning 保存学习记录、掌握度、诊断和错题。最新决定见 review-decisions.md。
参考：D:/桌面/大五上/无代码软件设计/期中作业-黑心医院模拟器。
约束：上一级 rules.txt。参考项目的 app 启动和 system/database 本次收归 system/utils，保持五类目录。
本次服务是同一后端进程内的业务模块，不意味着立即独立部署。

## 服务归属

|服务|维护责任|表|
|---|---|---|
|system|消息执行、路由、连接、事务与启动|无业务表|
|knowledge|知识树、关系、题目挂载与分类|Node、NodeRelation、QuestionNode|
|questions|题目内容、来源、多对多题库分区|Question、Partition、QuestionPartition|
|accounts|学生与教师注册、身份、凭据和登录会话|Account、AccountCredential、LoginSession|
|learning|作答记录、掌握度、诊断、错题本|AnswerRecord、NodeMastery、DiagnosticSession、WrongBookItem|
|textbooks|教材结构、片段、混合检索与证据|Textbook、TextbookChunk（是否继续使用文件索引待定）|
|generation|取材、出题偏好、LLM 编排|暂不持久化任务|
|imports|文档解析、OCR、预览草稿|暂不持久化导入任务|
|review|审核和审计|ReviewLog；通过 QuestionTable 更新审核状态|
|exams|组卷规则及试卷|Exam、ExamQuestion|

## 统一约定

每个领域对象独立文件；case class 的伴生对象声明 Encoder/Decoder；枚举的转换在伴生对象中。对象层已补齐 Scala 定义、跨服务 import、Instant 与中文字段注释。JSON 使用派生的对象结构，ID 表达为 { "value": ... }。业务消息的 plan 暂返回显式未实现错误；尚未完成实际编译验证。
API 使用消息字段承载输入、plan(connection): IO[Response]。服务可以调用任意公开 API plan 和 Table def；不得跨服务调用 utils。纯函数放所属服务 utils，采用 private[服务名] def。
Table 封装私有 SQL、绑定、执行、行映射；一个 SQL val 紧邻一个 IO 返回方法；初始化在同目录 Initializer。顶层事务覆盖题目与关联、审核与日志、试卷与明细；表方法不自行提交。
预期业务错误须有明确类型；具体错误 ADT 在业务 API 审核时补充，不以任意字符串吞掉异常。IO 不能自动保证事务，需要连接生命周期和回滚实现。
注册器从类型名称去掉 Message 后转小写；前端统一使用相同规则，后续实现需避免压缩后类名变更。鉴权如启用，应在路由将令牌转换为可信身份，不能直接信任署名。

## 优先审核的问题

1. 已确定教师与学生共用后端及数据库；accounts、learning 的类型已补入，执行逻辑尚未实现。
2. 已确定仅支持单句判断题：QuestionBody(statement: String, answer: Boolean)，true 为正确，false 为错误。不再提供选项、题型选择或组合答案。
3. 题目的单句、单一判断目标由命题与人工审核保证；解码器检查陈述非空，不能仅靠标点判定语义。旧题不自动转换。
4. 保留 legacy QualityLevel.RealExam 兼容值，但它与来源维度重叠，迁移前需决定是否移除。
5. 学科 domain 保持可扩展字符串；领域是展示根，不占用 NodeLevel。NodeLevel 兼容原项目的章/节/知识点，并支持 SubKnowledgePoint、SubSubKnowledgePoint 以及任意大于 5 的 DeeperKnowledgePoint(depth)，例如 depth=6 表示第六层知识点。
6. 题目修改后是否重新待审核仍待定；accounts 已定义，后续审核消息需由路由注入可信教师账户。现有 ReviewerAttribution 仅作署名，不能用于授权。
7. 组卷是否保存题目版本快照；自动组卷的比例取整、题量不足规则待定。
8. 数据库产品、教材索引继续文件存储还是入表、知识关系是否保留 Neo4j，均未锁定。

前端页面就近组织 components/hooks/objects/functions，共享 UI 在 components/ui，API 基础设施在 system/api，服务 API 在 apis/<service>。没有复制旧项目资源、数据库、密钥或依赖。
