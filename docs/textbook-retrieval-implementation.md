# 教材导入与检索

## 已实现
- 原资产仍保留于 data/textbook。
- Scala 启动时初始化教材表；表为空才导入，解析在事务外，整份教材在事务内写入。
- 本次导入 1 本教材、9106 次结构节点出现、2056 个 chunk、6949 条段落关联。
- 原结构仅有 6869 个不同 ID。重复出现以 ~occurrenceN 区分；最后出现保留原 ID，与原服务覆盖规则一致。原文件完整保留。
- 查询正文、页码、标题路径和结构均从 question-bank.db 读取；原 NumPy 索引覆盖 2010 个 chunk，未入索引的 46 个 chunk 仍保留在数据库。
- 搜索模式 sparse / dense / hybrid：jieba + BM25Okapi、原 hash 向量、RRF（k=60）。
- 两端新增 textbook-search 路径与导航，显示加载、失败、无结果、正文、路径和页码。

## API 契约
所有接口 POST 且要求登录。
- /api/listtextbooks：{} → Textbook[]
- /api/gettextbookstructure：{textbookId:{value:"physiology"}} → {textbookId,nodes}
- /api/searchtextbook：{query:"细胞膜",textbookId:{value:"physiology"},mode:"sparse",topK:10}
  → {query,textbookId,mode,numChunks,latencyMs,hits}
- hits 包含 chunk、rank、score、denseScore、sparseScore、fusionScore。
- numChunks 为数据库片段总数，非索引覆盖数；topK 为 1–50。

## 运行
正常使用 npm run dev。Python 计算环境已在本机 .venv-textbook 中安装。
新环境：python -m venv .venv-textbook，然后使用该环境 pip install -r backend/src/main/scala/services/textbooks/utils/requirements.txt。
可用 BIO_TEXTBOOK_PYTHON 指定 Python 可执行文件（其他系统必须配置对应路径）。

## 实现边界
- Scala 负责数据库、HTTP、类型和事务；数值计算暂保留本地 Python 适配器，保证 NumPy 和 jieba 兼容，不是纯 Scala 算法实现。
- Python 通过标准输入接收数据库 chunk，不读取原 records.jsonl 或 chunks.jsonl；仅读取归档索引矩阵、ID 与 manifest。
- 当前每次查询启动计算进程、重建 BM25；尚未实现常驻缓存。超时 60 秒并销毁进程。
- 查询连接自动提交，无显式事务；计算期间连接仍被借用。高并发前需拆分读取与计算调度。
- 本次保留原结构出现与父子关系，未增加 PDF 解析或旧业务的逻辑章归并展示；页面以原 chunk breadcrumb 展示路径。
- 表 SQL 使用标准 DDL 和绑定参数；字段 JSON 只在 Table 映射，领域对象仍为明确 Scala 类型。

## 修改位置
- services/textbooks/objects/textbook/TextbookData.scala：读取快照
- services/textbooks/tables/TextbookTable/TextbookTable.scala：四张关联表的初始化、导入、读取
- services/textbooks/api/InitializeTextbooksMessage.scala、SearchTextbookMessage.scala
- services/textbooks/routes/TextbooksRoutes.scala
- services/textbooks/utils/TextbookAssets.scala、TextbookRetrieval.scala、retrieval_worker.py、requirements.txt
- services/system/database/DatabaseSession.scala、services/system/utils/Main.scala、HttpApiServer.scala
- frontend/shared/components/textbooks/TextbookSearchPage.tsx、shared/components/ui/Navigation.tsx
- frontend/teacher、student 的 src/app/main.tsx 与 pages/TextbookSearchPage/index.tsx

## 验证
Scala 编译、两端 TypeScript 与 Vite 构建通过。
教师与学生账号三种检索模式均返回结果，未登录 401、空关键词 400。
SQLite foreign_key_check 无异常。界面尚未做浏览器交互验收。
