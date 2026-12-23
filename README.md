# bio-ai-system

Scala 3 + Cats Effect + Circe 后端，React + TypeScript + Tailwind + D3 前端。
目前已实现知识图谱、题库筛选搜索与节点题目读取；其他业务仍处于类型/骨架阶段。

## 开发启动

在项目根目录执行：

```powershell
npm --prefix frontend ci
npm run dev:stop
npm run dev
```

安装过依赖后只需 npm run dev。教师端 http://localhost:8000/teacher/login；学生端 http://localhost:8002/student/login。
前端热更新；后端源码保存后重新编译启动；Ctrl+C 统一停止。

[双前端结构与启动说明](docs/frontend-split.md)

[后端配置与检查说明](docs/development.md)

构建模式仍支持 frontend 中 npm run build 后，在 backend 中 sbt run。
两种模式共用项目 data 目录下的数据库，不可同时占用 8000。

- [数据库与题库交付说明](docs/database-and-question-bank.md)
- [知识图谱 API 契约与迁移说明](docs/knowledge-graph.md)
- [架构与类型审核](docs/architecture-review.md)

## 验证

在 backend 执行 `sbt "Test / runMain GraphSmoke"`；
在 frontend 执行 `npm run build` 和 `node scripts/check-graph.mjs`。


关闭残留进程：`npm run dev:stop`。详见 [停止命令说明](docs/dev-stop.md)。
