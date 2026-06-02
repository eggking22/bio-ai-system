# 第一阶段修改文件清单

## 数据库迁移脚本
- `scripts/migration_phase1.sql` - 数据库迁移脚本（新增 review_status 和 source_file 字段）

## 后端修改/新增文件

### 模型层（app/models/）
- **修改**: `app/models/question.py`
  - 新增 `ReviewStatus` 枚举类（pending/approved/rejected）
  - 新增字段 `review_status`（默认 pending）
  - 新增字段 `source_file`
  - 修改 `to_dict()` 方法，包含新字段

### 服务层（app/services/）
- **新增**: `app/services/word_parser.py`
  - `WordQuestion` 类 - Word 题目数据结构
  - `WordParser` 类 - Word 文档解析器
    - `parse_file()` - 解析 Word 文件
    - `_extract_text()` - 提取文本
    - `_split_questions()` - 切分题目
    - `_parse_single_question()` - 解析单道题目（识别题干、选项、答案、解析）

- **新增**: `app/services/review_service.py`
  - `ReviewService` 类 - 审核服务
    - `get_pending_questions()` - 获取待审核题目列表
    - `get_question_detail()` - 获取题目详情
    - `approve_question()` - 审核通过
    - `reject_question()` - 审核拒绝
    - `update_question()` - 更新题目
    - `reclassify_question()` - 重新分类（AI）

- **修改**: `app/services/exam_service.py`
  - 修改 `_fetch_questions()` 方法，增加 `review_status='approved'` 过滤

### 路由层（app/routers/）
- **新增**: `app/routers/word_import.py`
  - `POST /api/v1/import/word` - Word 导入接口
  - `GET /api/v1/import/health` - 健康检查

- **新增**: `app/routers/review.py`
  - `GET /api/v1/review/list-page` - 审核列表页面
  - `GET /api/v1/review/detail-page/{id}` - 审核详情页面
  - `GET /api/v1/review/list` - 获取待审核题目列表（API）
  - `GET /api/v1/review/{id}` - 获取题目详情（API）
  - `POST /api/v1/review/approve` - 审核通过（API）
  - `POST /api/v1/review/reject` - 审核拒绝（API）
  - `POST /api/v1/review/update` - 更新题目（API）
  - `POST /api/v1/review/reclassify/{id}` - 重新分类（API）

- **新增**: `app/routers/admin.py`
  - `GET /admin/import` - Word 导入页面
  - `GET /admin/review` - 审核列表页面（重定向）

- **修改**: `app/routers/import_router.py`
  - 修改 `import_question()` 函数，手动录入题目默认 `review_status='approved'`

### 主程序（app/）
- **修改**: `app/main.py`
  - 导入新路由器（word_import, review, admin）
  - 注册新路由

### 模板文件（app/templates/）
- **新增**: `app/templates/import.html` - Word 导入页面（Bootstrap UI）
- **新增**: `app/templates/review_list.html` - 审核列表页面（Bootstrap UI）
- **新增**: `app/templates/review_detail.html` - 审核详情页面（Bootstrap UI）

### 依赖文件
- **修改**: `requirements.txt`
  - 新增 `python-docx==1.1.0` - Word 解析
  - 新增 `jinja2==3.1.4` - 模板引擎
  - 新增 `python-multipart==0.0.9` - 文件上传

---

## 文件统计

| 类型 | 新增 | 修改 | 总计 |
|------|------|------|------|
| 数据库脚本 | 1 | 0 | 1 |
| 模型 | 0 | 1 | 1 |
| 服务 | 2 | 1 | 3 |
| 路由 | 3 | 1 | 4 |
| 模板 | 3 | 0 | 3 |
| 主程序 | 0 | 1 | 1 |
| 依赖 | 0 | 1 | 1 |
| **总计** | **9** | **5** | **14** |

---

## 数据库变更

### questions 表新增字段
- `review_status` VARCHAR(20) DEFAULT 'pending' - 审核状态
- `source_file` VARCHAR(255) - 来源文件名

### 新增索引
- `idx_questions_review_status` - 审核状态索引
- `idx_questions_source_file` - 来源文件索引

### 现有数据迁移
- 所有现有题目 `review_status` 设置为 `'approved'`