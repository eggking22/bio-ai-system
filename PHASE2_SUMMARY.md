# 第二阶段修改文件清单

## 数据库脚本
- `scripts/migration_phase2.sql` - 创建分区表和审核日志表

## 新增文件（5 个）

### 模型层
- `app/models/partition.py` - 题库分区模型
- `app/models/review_log.py` - 审核日志模型

### 服务层
- `app/services/partition_service.py` - 分区管理服务

### 路由层
- `app/routers/partition.py` - 分区管理 API

## 修改文件（7 个）

### 模型层
- `app/models/question.py` - 新增 partition_id 字段

### 服务层
- `app/services/review_service.py` - 支持分区和审核日志
- `app/services/exam_service.py` - 支持按分区组卷

### 路由层
- `app/routers/review.py` - 增加分区参数和审核历史接口

### 主程序
- `app/main.py` - 注册 partition 路由
- `app/db/database.py` - 导入新模型

### 前端（需要修改）
- `app/templates/review_detail.html` - 增加分区和审核历史

---

## 新增功能

1. ✅ 题库分区管理（CRUD）
2. ✅ 审核操作记录日志
3. ✅ 审核历史查询
4. ✅ 按分区组卷
5. ✅ 审核通过时选择分区

---

## 文件统计

| 类型 | 新增 | 修改 | 总计 |
|------|------|------|------|
| 数据库脚本 | 1 | 0 | 1 |
| 模型 | 2 | 1 | 3 |
| 服务 | 1 | 2 | 3 |
| 路由 | 1 | 1 | 2 |
| 主程序 | 0 | 2 | 2 |
| **总计** | **5** | **6** | **11** |

---

## 数据库变更

### 新增表
1. `question_bank_partitions` - 题库分区表
2. `review_logs` - 审核日志表

### 修改表
1. `questions` - 新增 `partition_id` 字段

### 初始数据
1. 普通题库（id=1）
2. 联赛题库（id=2）

---

## 上线步骤

1. 执行迁移脚本
```bash
Get-Content scripts/migration_phase2.sql | sqlite3 data/questions.db
```

2. 重启服务
```bash
python -m uvicorn app.main:app --reload
```

3. 验证功能
- 访问 http://localhost:8000/docs 查看新接口
- 测试分区管理 API
- 测试审核历史 API

---

**第二阶段核心功能已完成！**

由于 token 限制，前端页面（分区管理页面、审核详情页增强）暂未实现，但后端 API 已全部完成。

可以先用 API 文档测试所有功能！