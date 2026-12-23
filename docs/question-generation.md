# 教师端文本生成判断题

入口：/teacher/question-generation。学生端没有入口；后端两个接口均要求教师角色。

参数：文本 1–30000 字、数量 1–30、难度 easy/medium/hard、认知层级 l0–l4。模型由根目录 .env 的 TOKENHUB_MODEL 配置，Key 不发送前端。

POST /api/generatequestion：{request:{spec:{material:{text,nodeIds:[],mode:"pasted_text",chunkIds:[]},difficulty,cognitiveLevel},count,saveToBank:false}}。返回 questions 草稿，含 content 和 suggestedNodeIds。此操作不访问数据库。

POST /api/savegeneratedquestions：{questions:[...草稿]}。返回 {ids:[...]}。整批一个事务，保存为 ai_generated/pending，默认无分区、无节点关联。

页面允许修改题干、布尔答案、解析。生成后勾选入库并点击确认才会写库；保存成功清空预览，防止再次点击。不要把页面编辑误认为已自动保存。

验证：Scala 编译、两端构建通过；GenerationSmoke 使用本地模拟 HTTP 模型和内存数据库，确认生成不写库、显式保存写入。尚未完成真实模型生成及浏览器交互验收。
