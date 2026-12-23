# 教师端与学生端

```text
frontend/
├── teacher/
│   ├── src/
│   │   ├── pages/       # 独立教师页面，包含登录、图谱、题库
│   │   ├── apis/        # 教师业务 API 调用
│   │   └── app/         # main.tsx 应用入口
│   ├── index.html
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── package.json
├── student/            # 相同结构，页面与业务 API 可独立修改
├── shared/
│   ├── api/            # 通用请求、登录会话请求与错误处理
│   ├── objects/        # API 契约与领域类型
│   ├── components/     # 导航、登录态检查等通用组件
│   └── utils/          # 应用路径前缀与 Tailwind 公共样式
├── package.json        # npm workspaces 与统一构建命令
└── package-lock.json   # 两端共用依赖锁
```

## 开发

项目根目录执行 npm --prefix frontend ci，之后 npm run dev。

- 教师端：http://localhost:8000/teacher/login
- 学生端：http://localhost:8002/student/login
- 后端：127.0.0.1:8001；两端均代理 /api 与 /health。
- 登录后分别进入 /teacher/graph、/student/graph；题库分别为各前缀下的 question-bank。
- 两端前端均支持 Vite 热更新，后端保存源码后重新编译启动，Ctrl+C 统一停止。
- 单独启动前端：npm --prefix frontend run dev:teacher 或 dev:student（后端需要另行启动在8001）。

## 构建

项目根目录 npm run build 分别构建 teacher/dist 和 student/dist。
也可在 frontend 执行 npm run build --workspace teacher 或 --workspace student。
在 backend 执行 sbt run 的构建模式下，同一 8000 端口提供 /teacher/* 与 /student/* 两份产物。
原 /login、/graph、/question-bank 默认进入教师端对应路径。

两端继续共用后端、数据库和账号体系，当前展示相同功能；未新增角色权限差异。
本机相同 hostname 的不同端口共享会话 Cookie，因此在一个端登录或退出也影响同一浏览器另一端。
需要同时测试不同账号时，请使用两个浏览器或独立无痕会话。此拆分不是权限隔离，后续权限仍应在后端落实。

原 frontend/src 已迁移，不再作为入口。shared 不导入任何 teacher/student 页面；
页面级逻辑留在各自应用，避免将两个应用仅做成同一页面的壳。
