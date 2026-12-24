# 组卷、发布与学生作答

## 入口和规则

- 教师：`http://127.0.0.1:8000/teacher/exams`。
- 学生：`http://127.0.0.1:8002/student/exams`。
- 登录后按真实角色进入对应端；访问另一端页面时，登录守卫跳转到正确端口并保留试卷等共用页面路径。切换时保留 localhost/127.0.0.1 主机名，避免 Cookie 因主机名变化失效；同源部署保留部署端口。
- 筛选支持直接挂载知识节点、难度、题数（1–100）、审核状态、来源与是否包含真题。节点未选表示不限；不隐式扩大到后代节点。
- 抽题按题干去除空白、统一大小写去重，然后随机抽取。短缺返回实际数量与消息，不从其他条件补题。不做语义相似度去重。
- 教师可从预览移除题目、调整顺序和逐题分值；分值为正数、最多两位小数且不超过 1000。
- 保存同时写入试卷、题目顺序及内容/知识节点快照。保存后不可直接编辑，修改需重新组卷。
- 待审核题可保存草稿；已拒绝题不可保存。发布时每道题须审核通过，且当前题干、答案、解析、难度、认知层级与保存的快照一致，否则要求重新组卷。
- 审核是独立显式操作，教师可在预览或草稿详情中逐题确认通过；审核状态与前后快照日志同事务保存，审核署名来自登录账号。发布不自动审核。
- 默认每人一次、无截止时间，可选择允许重复作答以及本地时间输入的截止时间（传输保存为 UTC）。全体发布含之后注册的学生；指定学生发布只允许勾选学生账号。
- 草稿与未分配试卷不可被学生读取；作答前的学生 DTO 不含答案、解析或完整题库对象。
- 撤回是终态，不再次发布；停止新作答，保留历史数据。若要重新发放请新建试卷。
- 学生提交必须完整且每题只出现一次，不能夹带其他题目。使用快照判分；重复提交键及相同答案返回原结果，不重复累计记录。相同键提交不同答案被拒绝。

## 类型和表

| 数据 | 类型 / 表 |
|---|---|
| 筛选条件 | ExamSpec |
| 试卷主信息 | Exam / exams |
| 教师归属与发布状态 | ExamStatus、ExamPublication / exam_lifecycle |
| 题目 ID、顺序、分值 | ExamQuestion / exam_questions |
| 保存时内容与节点快照 | ExamQuestion / exam_question_snapshots |
| 指定学生分发 | exam_students |
| 提交与固定判分结果 | ExamAttempt、ExamAnswerResult / exam_attempts |
| 真实作答记录 | AnswerRecord / answer_records，mode=exam |
| 节点掌握度 | NodeMastery / node_masteries |
| 错题状态 | WrongBookItem / wrongbook_items |
| 审核前后快照 | ReviewLog / review_logs |

每个 Scala 对象独立文件，JSON 仅由 Table 层映射为数据库 TEXT。既有 exams 与 exam_questions 保留，用附表扩展，未归属旧试卷不会自动暴露给学生。

## 事务与权限

新试卷流程统一使用 `data/question-bank.db` 的 DatabaseSession。初始化该库的学习表，学生资料按可信登录账户 ID 创建；原 `data/student-learning.db` 保留，既有历史不会自动复制或合并。

- 保存草稿：主表、生命周期、关联、快照一个事务。
- 发布：审核校验、发布状态、指定学生分发一个事务。
- 审核：题目状态与审核日志一个事务。
- 提交：答卷、所有答题记录、节点掌握度和错题本一个事务。
- 发布、撤回、提交锁定同一试卷行；学习状态更新还锁定同一学生的账户行，保护跨试卷并发。数据库唯一约束补充保护提交键与次数序号。
- 路由从登录会话注入真实账号 ID；各 Message 再校验角色、教师归属或学生分发权限。非法访问返回 403。
- AI、文件解析、检索不参与组卷/提交事务。

掌握度暂用累计正确率，每个绑定节点均更新一次；至少 3 次且正确率 ≥80% 标记掌握，最近保留 20 次结果。错题保留最近 10 次错误，重答正确标记解决、再次错误重新打开。这是明确的基础规则，尚非诊断或自适应算法。

## API 契约

所有接口均为同源 POST `/api/<消息名去 Message 后小写>`；前端调用类与后端消息一一对应。身份字段不得由前端传入。

| 消息 | 请求字段 | 响应 |
|---|---|---|
| GenerateExamMessage | spec | ExamPreview：questions、requested、actual、message |
| SaveExamDraftMessage | name、description、spec、items（questionId、score、expectedContent） | ExamDetail |
| ListTeacherExamsMessage | 无 | Exam[]，仅本人 |
| GetTeacherExamMessage | examId | ExamDetail，包含固定快照 |
| ListExamStudentsMessage | 无 | 学生公开账号资料 |
| PublishExamMessage | examId、allStudents、studentIds、allowRepeat、deadline | Exam |
| WithdrawExamMessage | examId | Exam |
| ListStudentExamsMessage | 无 | StudentExamView[] |
| GetStudentExamMessage | examId | StudentExamView，不含答案 |
| SubmitExamMessage | examId、submissionKey、answers（questionId、selected） | ExamAttempt，提交后含答案与解析 |
| ReviewQuestionMessage | questionId、action、expectedContent、reason | 审核后的 Question |

注意 `QuestionId` 在题库/保存/审核 API 中为 `{value:number}`；学生答卷 DTO 使用 `questionId:number`；examId 请求为 number。布尔答案 false 不等于未作答。

## 验证和当前范围

`ExamWorkflowSmoke` 在独立内存库覆盖抽题去重/短缺、角色/归属、草稿隔离、指定分发、快照稳定、审批与日志、提交幂等、禁止重复、允许重复、截止与撤回、各事务故障回滚以及并发每人一次约束。`DatabaseSmoke` 验证原始题库迁移、筛选和 SQLite 配置。两端执行 TypeScript/Vite 构建。

实际运行服务已通过两端 Vite 代理核对：页面及健康检查 200；未登录查询试卷 401；教师查询自己的试卷、学生名单和抽题 200；学生查询已分配试卷 200；学生调用教师列表、详情、抽题、保存、发布、撤回和审核全部 403，伪造 teacher 字段无效；教师调用学生列表、详情和提交接口全部 403。核对只读取和发送应被拒绝的写入请求，没有创建、审核或发布实际题目/试卷。角色 URL 的开发端口、主机名保留、同源部署和查询参数清理共 5 项检查通过；两个前端重新构建通过。

当前不包含教师成绩统计页、学生历史答卷浏览页、试卷计时、自动多批出卷或诊断算法。历史成绩已持久化，不因撤回删除。发布后返回本次结果，允许重复作答时学生会看到上一次的答案，这是当前明确规则。
