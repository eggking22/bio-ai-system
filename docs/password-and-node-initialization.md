# 密码与节点挂载属性

学生和教师注册请求均已有 password；新增共用 LoginRequest(username, password)。
Account 公开资料不含密码；AccountCredential.passwordHash 为服务端私有持久化字段。
需要通过标准的带随机盐密码哈希实现存储和验证，不能保存明文或可逆加密密码。
此次仅完成属性定义，尚未实现注册、登录、哈希计算和数据库写入。

SaveQuestionMessage 初始化 partitionIds 与 nodeIds，默认空列表，可分别指定多个 ID。
QuestionPartition、QuestionNode 分别保存两种多对多关联；后续 SQL 需要联合唯一约束。
QuestionAssignments 是两类关联的响应结构，不额外建表；JSON 缺少列表时默认空，并对显式列表去重。
GeneratedQuestion.suggestedNodeIds 是候选建议；保存时明确选择的 nodeIds 才是直接挂载关系。

题目挂载到 2.2.1 后，数据库只保存该节点关联。
前端显示规则：节点展示自身及其子树挂载的题目，按题目 ID 去重。
因此 2.2 可见此题，2.2.1 可见此题，2.2.1.1 不可见；如果题目另外显式挂在 2.2.1.1，则该节点也可见。
子树关系依据 Node.parentId，后端初始化不展开祖先或后代列表。
