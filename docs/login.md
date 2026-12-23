# 登录与开发账号

访问 /login，登录成功进入 /graph。学生和教师目前都能浏览 /graph 与 /question-bank，导航显示用户名与角色。

| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| student1 | 123456 | student |
| teacher1 | 123456 | teacher |

账号在 question-bank.db 的 accounts 表初始化，仅首次创建，不覆盖已有密码。
密码使用 JDK PBKDF2-HMAC-SHA256（随机盐、600000 次）；会话随机令牌仅以 SHA-256 摘要存入 login_sessions。
Cookie 为 HttpOnly、SameSite=Strict，8 小时过期，退出时删除服务端会话。
本机 HTTP 开发环境不设置 Secure；上线 HTTPS 时需启用 Secure 并移除/更换开发账号。

API 均为 POST：
- /api/login：{username,password}，返回 {id,username,role}，通过 Set-Cookie 设置会话。
- /api/me：{}，返回当前账户资料；未登录/过期返回 401。
- /api/logout：{}，撤销会话并清除 Cookie。

现有图谱和题库 API 已要求有效登录。当前两种角色权限一致，后续差异应在后端按可信角色实施。
注册、找回密码、修改密码、登录限流与登录审计尚未实现。
启动方式保持项目根目录 npm run dev。
