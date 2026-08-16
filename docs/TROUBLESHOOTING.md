# 生物竞赛 AI 教辅系统 - 故障排查指南

## 一、快速诊断

### 1.1 健康检查

访问以下接口检查系统状态：

```bash
curl http://localhost:8000/health
```

**预期响应**：
```json
{
  "status": "ok"
}
```

### 1.2 服务状态检查

```bash
curl http://localhost:8000/api/v1/graph/data
```

**预期响应**：
```json
{
  "nodes": [...],
  "links": [...]
}
```

---

## 二、常见问题诊断

### 2.1 服务无法启动

**症状**：
```
ERROR: [Errno 48] Address already in use
```

**诊断步骤**：

1. 检查端口占用：
```bash
lsof -i :8000
# 或
netstat -tuln | grep 8000
```

2. 杀掉占用进程：
```bash
pkill -f "uvicorn"
```

3. 重新启动：
```bash
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 2.2 知识图谱页面空白

**症状**：
- 图谱区域显示空白
- 没有任何节点和边

**诊断步骤**：

1. **打开浏览器控制台**（F12）
2. **查看 Console 标签**，寻找错误信息

**常见错误**：

#### 错误 1：无法加载图谱数据
```
Failed to load resource: the server responded with a status of 500 (Internal Server Error)
```

**解决方案**：
```bash
# 查看后端日志
tail -50 logs/app.log

# 检查数据库文件
ls -la bio_ai.db

# 测试 API
curl http://localhost:8000/api/v1/graph/data
```

#### 错误 2：数据格式错误
```
TypeError: Cannot read properties of undefined (reading 'length')
```

**解决方案**：
- 访问调试页面：`http://localhost:8000/debug`
- 点击"测试图谱数据"
- 查看 API 响应格式

#### 错误 3：节点展开逻辑错误
```
Uncaught Error: Cannot set properties of undefined
```

**解决方案**：
- 清除浏览器 localStorage：
```javascript
localStorage.clear()
location.reload()
```

### 2.3 组卷页面无法加载题目

**症状**：
- 组卷详情页面显示空
- 右上角购物车数量为 0
- 添加题目后不更新

**诊断步骤**：

1. **检查浏览器控制台**：
```
GET /api/v1/exams/from-selected?question_ids=3&question_ids=15 422
```

**解决方案**：

#### 问题 1：接口不存在
- 确认 `app/routers/exams.py` 中存在 `/from-selected` 接口
- 检查路由顺序（固定路由在动态路由之前）

#### 问题 2：参数格式错误
- 确认前端使用重复参数格式
- 访问测试页面验证

```bash
# 正确的 URL
curl "http://localhost:8000/api/v1/exams/from-selected?question_ids=3&question_ids=15"
```

### 2.4 AI 题目生成失败

**症状**：
- 点击"生成题目"无响应
- 显示错误提示
- 长时间等待无结果

**诊断步骤**：

1. **检查 API 配置**：
```python
# 查看 app/config.py
ZHIPU_API_KEY = "your_api_key_here"
```

2. **测试 API 连接**：
```bash
# 手动测试 LLM 服务
curl -X POST https://open.bigmodel.cn/api/paas/v4/chat/completions \
  -H "Authorization: Bearer your_api_key" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "glm-4",
    "messages": [{"role": "user", "content": "你好"}]
  }'
```

3. **查看后端日志**：
```bash
tail -f logs/app.log
```

**常见错误**：

#### 错误 1：API 密钥无效
```
ERROR: Invalid API key
```

**解决方案**：
- 检查 API 密钥是否正确
- 确认 API 密钥未过期
- 重新配置密钥

#### 错误 2：网络连接失败
```
ERROR: Connection timeout
```

**解决方案**：
- 检查网络连接
- 检查代理设置
- 尝试使用 VPN

#### 错误 3：JSON 解析失败
```
ERROR: Failed to parse LLM response
```

**解决方案**：
- 查看后端日志中的原始响应
- 检查 Prompt 格式
- 联系 AI 服务提供商

### 2.5 题目导入失败

**症状**：
- Word 文档导入失败
- 显示解析错误
- 导入数量为 0

**诊断步骤**：

1. **检查文档格式**：
```
1. 题目内容
A. 选项1
B. 选项2
C. 选项3
D. 选项4
答案：A
解析：题目解析...
```

2. **查看后端日志**：
```bash
tail -f logs/app.log
```

**常见错误**：

#### 错误 1：文档格式不正确
```
ERROR: Invalid document format
```

**解决方案**：
- 检查文档是否为 .docx 格式
- 检查题目格式是否符合要求
- 使用调试页面测试单个题目

#### 错误 2：编码问题
```
ERROR: UnicodeDecodeError
```

**解决方案**：
- 确保文档使用 UTF-8 编码
- 转换文档编码
- 检查特殊字符

---

## 三、性能问题

### 3.1 图谱渲染缓慢

**症状**：
- 图谱加载时间 > 10 秒
- 拖动节点卡顿
- 帧率 < 30 FPS

**诊断步骤**：

1. **检查节点数量**：
```javascript
// 在浏览器控制台执行
console.log('节点数量:', state.nodes.length)
console.log('边数量:', state.links.length)
```

2. **检查渲染性能**：
```javascript
// 在浏览器控制台执行
console.time('render')
updateGraph()
console.timeEnd('render')
```

**解决方案**：

#### 优化 1：减少初始加载
- 只加载 level 0 和 level 1 节点
- 按需加载子节点

#### 优化 2：使用虚拟滚动
- 只渲染可见节点
- 超出视口的节点不渲染

#### 优化 3：使用 Canvas
- 使用 Canvas 替代 SVG
- 减少内存占用

### 3.2 数据库查询缓慢

**症状**：
- API 响应时间 > 5 秒
- 数据库 CPU 占用率高

**诊断步骤**：

1. **检查数据库文件大小**：
```bash
ls -lh bio_ai.db
```

2. **检查慢查询**：
```bash
# 启用慢查询日志
echo "PRAGMA journal_mode=WAL;" | sqlite3 bio_ai.db
```

**解决方案**：

#### 优化 1：添加索引
```sql
CREATE INDEX idx_question_status ON questions(review_status);
CREATE INDEX idx_question_difficulty ON questions(difficulty);
CREATE INDEX idx_node_level ON nodes(level);
CREATE INDEX idx_node_domain ON nodes(domain);
```

#### 优化 2：使用分页查询
```python
# 使用 limit 和 offset
query.limit(20).offset(0)
```

#### 优化 3：缓存热点数据
- 使用 Redis 缓存
- 使用内存缓存

---

## 四、数据库问题

### 4.1 数据库文件损坏

**症状**：
```
sqlite3.OperationalError: database disk image is malformed
```

**解决方案**：

1. **备份损坏的数据库**：
```bash
cp bio_ai.db bio_ai.db.backup
```

2. **尝试修复**：
```bash
sqlite3 bio_ai.db "PRAGMA integrity_check;"
```

3. **如果修复失败，从备份恢复**

### 4.2 数据库锁定

**症状**：
```
sqlite3.OperationalError: database is locked
```

**解决方案**：

1. **检查是否有其他进程占用**：
```bash
lsof bio_ai.db
```

2. **重启服务**：
```bash
pkill -f "uvicorn"
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

3. **删除锁文件**：
```bash
rm -f bio_ai.db-wal bio_ai.db-shm
```

---

## 五、前端问题

### 5.1 样式错乱

**症状**：
- 页面样式显示异常
- 布局错乱
- 字体不正确

**解决方案**：

1. **清除浏览器缓存**：
```
Ctrl+Shift+Delete
```

2. **强制刷新**：
```
Ctrl+F5
```

3. **检查静态文件加载**：
```javascript
// 在浏览器控制台执行
document.querySelectorAll('link, script')
```

### 5.2 JavaScript 错误

**症状**：
- 按钮点击无响应
- 页面功能异常
- 控制台显示错误

**解决方案**：

1. **查看控制台错误**（F12 → Console）

2. **检查版本兼容性**：
- 确认使用现代浏览器
- 检查 ES6+ 支持

3. **调试代码**：
```javascript
// 添加 console.log
console.log('调试信息', variable)
```

---

## 六、网络问题

### 6.1 无法连接到 AI 服务

**症状**：
- AI 题目生成失败
- 提示网络错误

**诊断步骤**：

1. **测试网络连接**：
```bash
ping open.bigmodel.cn
```

2. **测试 API 连接**：
```bash
curl -I https://open.bigmodel.cn
```

3. **检查代理设置**：
```bash
echo $http_proxy
echo $https_proxy
```

**解决方案**：

- 检查防火墙设置
- 配置代理
- 使用 VPN

### 6.2 CORS 错误

**症状**：
```
Access to fetch at '...' has been blocked by CORS policy
```

**解决方案**：

1. **检查后端 CORS 配置**：
```python
# app/main.py
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"]
)
```

2. **重启服务**

---

## 七、日志分析

### 7.1 日志位置

- 应用日志：`logs/app.log`
- 错误日志：`logs/error.log`

### 7.2 查看日志

**实时查看**：
```bash
tail -f logs/app.log
```

**查看最近 50 行**：
```bash
tail -50 logs/app.log
```

**搜索错误**：
```bash
grep "ERROR" logs/app.log
```

### 7.3 日志级别

```
DEBUG: 调试信息
INFO: 一般信息
WARNING: 警告信息
ERROR: 错误信息
```

---

## 八、调试工具

### 8.1 调试页面

访问 `http://localhost:8000/debug` 进行系统诊断：

**功能**：
- API 连接测试
- 图谱数据测试
- 题库数据测试
- 性能监控

### 8.2 API 测试工具

使用 curl 或 Postman 测试 API：

```bash
# 测试图谱数据
curl http://localhost:8000/api/v1/graph/data

# 测试搜索节点
curl "http://localhost:8000/api/v1/nodes/search?q=糖&limit=5"

# 测试获取题目
curl http://localhost:8000/api/v1/questions/all?limit=5
```

### 8.3 数据库检查

使用 SQLite 命令行：

```bash
sqlite3 bio_ai.db

# 查看表
.tables

# 查看题目数量
SELECT COUNT(*) FROM questions;

# 查看节点数量
SELECT COUNT(*) FROM nodes;

# 退出
.quit
```

---

## 九、紧急恢复

### 9.1 数据备份

**备份数据库**：
```bash
cp bio_ai.db bio_ai.db.backup.$(date +%Y%m%d_%H%M%S)
```

**备份配置**：
```bash
tar -czf config_backup.tar.gz app/config.py
```

### 9.2 数据恢复

**从备份恢复**：
```bash
# 停止服务
pkill -f "uvicorn"

# 恢复数据库
cp bio_ai.db.backup bio_ai.db

# 启动服务
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 9.3 重置系统

**完全重置**（警告：会删除所有数据）：

```bash
# 停止服务
pkill -f "uvicorn"

# 删除数据库
rm -f bio_ai.db

# 清空日志
rm -f logs/*.log

# 启动服务
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

---

## 十、获取帮助

### 10.1 自助资源

- 完整用户指南：`docs/USER_GUIDE.md`
- 快速开始：`docs/QUICK_START.md`
- 架构文档：`docs/ARCHITECTURE.md`
- API 文档：`docs/API_REFERENCE.md`

### 10.2 收集诊断信息

**创建诊断报告**：

```bash
# 收集系统信息
echo "=== 系统信息 ===" > diagnose.txt
uname -a >> diagnose.txt
python3 --version >> diagnose.txt

# 收集服务状态
echo "=== 服务状态 ===" >> diagnose.txt
curl -s http://localhost:8000/health >> diagnose.txt

# 收集数据库信息
echo "=== 数据库信息 ===" >> diagnose.txt
sqlite3 bio_ai.db "SELECT COUNT(*) FROM questions;" >> diagnose.txt
sqlite3 bio_ai.db "SELECT COUNT(*) FROM nodes;" >> diagnose.txt

# 收集最近日志
echo "=== 最近日志 ===" >> diagnose.txt
tail -20 logs/app.log >> diagnose.txt
```

### 10.3 联系支持

**联系信息**：
- 开发者：雷丹
- 问题反馈：[待补充]

**提供以下信息**：
1. 问题描述
2. 重现步骤
3. 错误信息
4. 诊断报告
5. 浏览器信息（版本、控制台错误）

---

**文档版本**：1.0
**最后更新**：2025-06-05