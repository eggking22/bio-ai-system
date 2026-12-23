# 教材类型审核（等待通过）

本轮仅保留资产和定义 Scala 类型，不执行数据库导入或检索迁移。

## 资产
原目录：D:/openclaw/workspace-agent-2/bio-ai-system2.0/bio-ai-system/data/textbook
新目录：data/textbook
共 14 文件、59,479,033 字节，逐文件 SHA-256 比对通过。
清单：textbook-assets-manifest.json。保留原 raw、structure、chunks、index。
索引：physiology，2010 chunks，hash embedding，1024 维。
原资产为只读归档用途；此阶段不清洗、不重建索引。

## 待审核类型
- Textbook / TextbookId：沿用教材 ID、标题、学科。来源路径记录在资产清单，不塞入公开教材对象。
- StructureNodeId：原节点 ID；节点身份按 textbookId + id 确定。
- StructureNodeKind：Document、Chapter、Section、Paragraph。
- TextbookStructureNode：父节点、类别、原 level、同级顺序、标题、正文、页码和识别信息。无固定深度限制，parentId 为 None 表示根。
- TextbookChunk：原 chunk ID、正文、标题路径、页码；paragraphIds 改为 List[StructureNodeId]，增加 chunkIndex。
- ChunkParagraph：片段和段落的关联及顺序；将来从 paragraphIds 映射关系表，不能独立维护两份不一致数据。
- RetrievalConfig：两路候选数量默认 20，RRF 常数 60，默认返回 5，最短 chunk 10 字。
- IndexManifest：索引版本、模型、维度、配置与数据指纹、数量、生成时间。原时间无时区，用 LocalDateTime，禁止擅自标记为 UTC。
- SearchHit：score 为当前模式排序分；denseScore、sparseScore、fusionScore 为 Option[Double]；rank 从 1 开始。
- SearchTextbookResponse：query、教材、模式、索引 chunk 数量、耗时、命中列表。
- TextbookStructureResponse：教材 ID 与有序扁平节点列表，通过 parentId 还原树。

## 审核约束
原资产的 bbox 等详细信息仍完整保留在文件中，本轮领域类型只纳入结构和检索需要的字段。
导入层负责原 snake_case 字段和本项目类型间的映射。
结构层级、同级顺序、关联完整性以及检索参数范围在后续执行层校验。
本轮未修改 SearchTextbookMessage 的返回契约；下一阶段再同时切换消息和路由。
未新增 TextbookEvidence。未运行数据库初始化或写入已有数据库。
批准这些类型后，继续结构迁移与数据库建设。
