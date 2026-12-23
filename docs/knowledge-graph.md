> 更新：题库现已迁入 284 道待审核判断题，数据库改为项目根目录 data/question-bank.db；最新结构以 [数据库与题库交付说明](database-and-question-bank.md) 为准。下文无题目与 JSON 整对象存储描述是上一阶段记录。

# 知识图谱：实现范围与 API 契约

## 页面行为

/graph 初始显示 11 个学科，双击学科展开章节，继续双击逐层展开或收起。
单击任意节点打开题目面板；支持拖动节点、缩放、收起全部。
颜色沿用旧页面各学科配色，背景保持白色与浅灰蓝。

学科是前端根据 domain 派生的分组，不占数据库知识节点。
GraphNode 是图谱传输对象，id/parentId 使用字符串，depth 支持任意深度。

## 显式 API 契约

统一 POST /api/{消息类名去掉 Message 后全部小写}，JSON 请求/响应。
Scala：knowledge/objects/apiTypes；TypeScript：src/objects/knowledge/Graph.ts。
前端消息类：src/apis/knowledge；后端注册：KnowledgeRoutes.apiMessages。

| 路由 | 请求 | 成功响应 |
| --- | --- | --- |
| POST /api/getgraph | {} | {nodes: GraphNode[], links: GraphLink[]} |
| POST /api/getnodequestions | {nodeIds: string[]} | {questions: GraphQuestion[]} |
| GET /health | 无 | {status: "ok"} |

GraphNode：id、name、domain、sectionCode 为 string；depth、importance 为 number；parentId 为 string 或 null；tags 为 string[]。
GraphLink：source、target、relationType 为 string，关系值 related / prerequisite；所属关系由 parentId 绘制。
GraphQuestion：id 为 number；statement、difficulty、reviewStatus 为 string；nodeIds 为 string[]（所有直接挂载节点）。
difficulty 为 easy / medium / hard；reviewStatus 为 pending / approved / rejected。列表不返回标准答案。

空题库返回 {"questions":[]}。不存在的节点、非法参数返回 HTTP 400 {"error":"说明"}；
未知 API 为 404，方法不支持为 405，服务错误为 500。
nodeIds 上限 10000；后端仅匹配传入的直接挂载节点，并对题目去重。

**可见性在前端实现**：根据 parentId 收集“选中节点 + 全部后代”，将这些真实节点 ID 交给 API。
因此题目直接挂载 2.2.1 时，选择 2.2 可以看到，选择 2.2.1.1 看不到。
不依赖章节编号前缀；学科分组会收集整个学科。
当前无题目；后续命题流程在同一事务内调用 QuestionTable.insert 和 QuestionNodeTable.insert 即可接入现有页面。
本次没有新增命题、答题、账号认证或题目编辑接口；当前图谱是本机开发浏览入口。

## 数据迁移

来源：D:/openclaw/workspace-agent-2/bio-ai-system2.0/bio-ai-system/data/seed/all_nodes.json。
原项目不修改；节点迁入 backend/src/main/resources/knowledge-nodes.json，
关系迁入 knowledge-links.json，启动时导入新项目 SQLite 数据库。

迁移 1896 个知识节点：182 章节、849 节、865 知识点；11 学科，2078 条相关/先修关系。
保留原节点 ID、名称、学科、章节编号、重要度和标签。
为旧节点补齐 parentId：在同学科同章节的上一层寻找 ID 前缀或最长章节编号前缀匹配，唯一候选兜底。
章节 parentId 为 null；所有非根节点均有有效父节点，关系无悬空端点。
按层级导入，重复启动不会重复插入或覆盖用户修改。

本阶段仅初始化 nodes、node_relations、questions、question_nodes。
questions 使用已有 Question 类型的 JSON 持久化；其他服务表仍待后续阶段落实。
所有路由共用 DatabaseSession 的连接/事务机制，成功提交、异常回滚。
测试使用独立内存数据库，不向开发库写入示例题。

