# 关闭残留开发进程（Windows）

在项目根目录执行：

```powershell
npm run dev:stop
npm run dev
```

dev:stop 关闭本项目开发监控器、教师/学生 Vite、sbt/JVM 及其子进程，并检查 8000、8001、8002 是否释放。
重复执行是安全的；已经停止时仍成功退出。

识别方式：
- 新版启动将监控器 PID、启动时刻和项目路径写入 .dev/process.json；该文件不提交。
- 使用完整项目路径识别 Vite 和后端，兼容旧版残留。
- 通过已确认的项目子进程识别旧版监控器，并收集进程树。
- 每个 PID 在停止前复核创建时间，避免误停复用该 PID 的其他程序。
- 不使用 taskkill /IM node.exe，也不直接杀掉所有端口占用者。

若端口属于无法确认归属的进程，会保留该进程、输出 PID 并返回失败。
可先预览：

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/dev-stop.ps1 -Preview
```

这是开发环境强制停止命令，会中断正在执行的请求，但不删除数据库或项目文件。
正常工作仍可 Ctrl+C 退出；直接关闭终端后可用 dev:stop 清理。
