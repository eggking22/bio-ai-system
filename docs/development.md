> 双前端拆分后，教师端8000、学生端8002，后端8001；最新入口及构建方式见 [双前端说明](frontend-split.md)。

# 开发启动与后端基础设施

当前页面的数据来自 Scala API 与 SQLite，不是静态假数据。以前通过 Scala 提供 frontend/dist，因此改前端源码后必须重新 build。

## 推荐开发方式

项目根目录执行：

```powershell
npm --prefix frontend ci
npm run dev
```

首次已安装依赖后只需 npm run dev。需要 Node.js 22+、JDK 17+；sbt 或 SBT_LAUNCH_JAR。
Windows 会尝试使用已安装 IntelliJ Scala 插件的 sbt-launch.jar；无需把本机用户目录写死进脚本。
JAVA_HOME 可显式指定 JDK；PATH 是旧 Java 时会尝试 Program Files/Java 下的 JDK 17+。

- http://localhost:8000/question-bank：题库管理。
- http://localhost:8000/graph：知识节点。
- Vite 在 8000 提供源码页面与热更新，将 /api 和 /health 转发到 Scala 8001。
- 保存 backend/src 下文件、build.sbt 或 project/build.properties 后，停止本脚本启动的旧后端并重新编译启动。此期间 API 会短暂不可用；编译失败会显示日志，修复并保存后重试。
- 修改启动脚本、环境变量或新增依赖后需要重新运行 npm run dev。
- Ctrl+C 停止本脚本启动的进程树；不会按端口强行杀死无关程序。端口被占用时直接报错。
- Windows 使用 taskkill /T /F 清理自己的进程树，属于开发用强制重启；SQLite 事务保证未提交写入不会变成半次业务操作。正式部署应使用服务管理器的正常停止流程。

## 保留构建模式

在 frontend 执行 npm run build，再在 backend 执行 sbt run，后端默认 8000 同时提供构建页面和 API。
不要同时运行两种模式占用同一个 8000 端口。

## 配置与基础设施

- ServerConfig / ServerConfiguration：BIO_PORT、BIO_SERVE_FRONTEND、BIO_PROJECT_ROOT；默认仅监听本机。
- Main：解析迁移资源、初始化两个数据库并管理生命周期。
- HttpApiServer：HTTP 传输、请求体 1 MiB 限制、请求 ID、耗时日志与错误响应。
- APIMessageRouter：统一合并各服务已实现消息注册。
- DatabaseSession：HikariCP、事务提交/回滚、资源释放；连接获取超时 5 秒、验证超时 2 秒。
- 数据库默认路径以 BIO_PROJECT_ROOT/data 为基准；统一脚本固定项目根，避免从不同目录启动创建不同数据库。
- GET /health/live：HTTP 进程存活；GET /health：两个数据库都可查询才返回 ok。
- 400 参数错误、404 未注册接口、405 方法错误、413 请求过大、501 未实现功能、503 数据库暂不可用、500 未预期错误。
- X-Request-Id 可关联后端日志；日志不记录请求体和数据库密码。
- sbt run 使用独立 JVM，隔离运行期与构建进程；JDK 24 下依赖仍可能输出兼容性警告。

浏览、筛选、搜索和图谱读取已接真实数据库。审核、组卷和学生作答等仍未实现；更换启动方式不会使这些占位业务自动可用。

## 手动验证

1. 启动后等待控制台“前后端已就绪”。
2. GET /health 返回 ok；POST /api/listquestions 返回迁移题。
3. 页面 HTML 含 /@vite/client，说明提供的是开发页面而非旧 dist。
4. 修改前端文本可更新页面；修改后端源码后查看重新编译和就绪日志。
5. 修改代码出现编译错误时，保留终端查看错误，修复保存后重新编译。
