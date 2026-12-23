# 教材与知识图谱出题

教师端三个入口：
- `/teacher/textbook-generation`：选择教材、输入或选择章节，从匹配章节的文段中勾选素材。
- `/teacher/chunk-generation`：按 BM25 关键词检索并勾选文段。
- `/teacher/graph-generation`：勾选知识节点，从直接关联的文段中选择素材。

原 `/teacher/question-generation` 保留粘贴文本出题。三个新入口共用生成预览，可设置数量、难度、认知层级；默认不入库，支持勾选保存、勾选重新生成。切换素材会询问是否清空预览。

## chunk 分类

`TextbookChunk.nodeIds: List[NodeId]` 表达多节点关联。`textbook_chunk_nodes` 使用 `(book_id,chunk_id,node_id)` 复合主键和外键。未分类片段允许空列表；旧资产不伪造关联。

章节和检索入口提供两种分类操作：
- 按章节标题识别关联：标题路径包含知识节点全名时追加关联，保留已有人工分类；未命中时不猜测。
- 保存所选片段分类：使用当前勾选的节点替换所选片段的关联，空列表可清除。替换在同一事务内完成。

知识图谱入口按直接关联读取，不自动扩大到父子节点。初次使用请先对教材片段分类。

## API 契约

以下接口需要教师登录，均为 POST：
- `/api/listgenerationmaterials`：`{}` → `TextbookData[]`，包括 chunk 的持久化 nodeIds。
- `/api/savechunknodes`：`{textbookId:{value},chunkIds:[{value}],nodeIds:[{value}]}` → `{saved:true}`。
- `/api/classifychunknodes`：`{textbookId:{value},chunkIds:[{value}]}` → `{added:数量}`。
- `/api/generatequestion`：保留已有 request 结构；`request.spec.material` 使用 `text,textbookId,nodeIds,chunkIds,mode`。
  - 章节 `mode=section`，检索 `mode=retrieval`，图谱 `mode=graph`；必须提供 textbookId 与 chunkIds。
  - 后端忽略教材模式的客户端 text，重新从数据库读取；图谱模式额外验证片段与选择的节点直接关联。
  - 生成模型只接收解析后的正文、题数、难度、认知层级；图谱候选不进入题目生成请求，题目生成后再分类。
  - 最多 100 个片段、30000 字，超限明确拒绝，不静默截断。
- `/api/savegeneratedquestions`：草稿新增可选 `textbookChunkIds`，保存到 QuestionProvenance；兼容旧草稿未传此字段。

## 实现位置

- `services/textbooks/objects/textbook/`：TextbookChunk、ChunkNode。
- `services/textbooks/tables/ChunkNodeTable/`：标准 SQL 和多对多关联映射。
- `services/textbooks/api/`：分类与人工关联 API。
- `services/questions/objects/generation/api/`：素材读取、校验与生成流程。
- `frontend/teacher/src/pages/GenerationSources/`：三个独立路由的素材选择界面。
- `frontend/teacher/src/pages/QuestionGenerationPage/`：复用生成预览与入库流程。

## 验证

`npm run build` 检查教师与学生前端。`Test/runMain GenerationMaterialsSmoke` 使用隔离数据库验证多对多关联、回滚、无效节点拒绝、正文防篡改与清空关联。`Test/runMain GenerationSmoke` 使用本地模拟模型验证默认不入库、显式保存。真实模型的题目质量仍需人工审核。
