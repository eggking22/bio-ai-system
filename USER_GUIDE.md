# 生物竞赛 AI 教辅系统 - 用户使用手册

## 快速开始

### 1. 启动服务

```bash
# 安装依赖
pip install -r requirements.txt

# 启动服务
python -m uvicorn app.main:app --reload
```

服务启动后访问：
- **管理后台**: http://localhost:8000/admin/import
- **API 文档**: http://localhost:8000/docs
- **根路径**: http://localhost:8000/

---

## 功能模块

### 一、Word 题库批量导入

#### 1.1 访问导入页面

在浏览器中打开：http://localhost:8000/admin/import

#### 1.2 上传 Word 文件

**支持格式**: .docx、.doc

**操作方式**:
1. 点击上传区域选择文件
2. 或直接拖拽文件到上传区域

#### 1.3 导入结果

上传完成后，系统会显示：
- ✅ 成功导入的题目数量
- ✗ 失败的题目数量
- 每道题目的导入状态和 ID

**状态说明**:
- `success`: 导入成功
- `skipped`: 题目已存在（跳过）
- `failed`: 导入失败

#### 1.4 Word 文件格式要求

**题目格式示例**:
```
1. DNA复制发生在？
A. DNA是双链结构
B. 碱基配对遵循A-T、G-C原则
C. 两条链平行反向
D. 磷酸基团位于螺旋内侧

答案：A
解析：DNA双螺旋结构中，磷酸基团和脱氧核糖构成骨架，位于螺旋外侧。

2. 下列关于蛋白质变性的说法，正确的是：
A. 变性后肽键断裂
B. 变性是不可逆过程
C. 变性后失去生物活性
D. 变性只影响一级结构

答案：C
```

**格式规范**:
- **题号**: 支持 `1.`、`1、`、`1．` 开头
- **选项**: 支持 `A.`、`B)`、`（A）` 等格式
- **答案**: 支持 `答案：A`、`Answer: A` 等
- **解析**: 支持 `解析：xxx`、`Explanation: xxx` 等
- **分隔**: 题目之间用空行分隔

**注意事项**:
- 答案和解析可选，系统会自动识别
- 如果没有答案，导入后需手动填写
- 系统会自动调用 AI 分类，生成知识点标签

---

### 二、人工审核

#### 2.1 访问审核列表

在浏览器中打开：http://localhost:8000/admin/review

或访问：http://localhost:8000/api/v1/review/list-page

#### 2.2 查看待审核题目

审核列表展示：
- 题目 ID
- 题干预览
- 答案
- 知识点标签（AI 识别）
- 来源文件
- 创建时间

**搜索功能**:
- 输入关键词搜索题干或解析
- 点击"搜索"按钮
- 点击"清空"按钮清除搜索

#### 2.3 快速审核

在列表页可以直接进行操作：

**通过**:
1. 点击"通过"按钮
2. 确认操作
3. 题目状态变为 `approved`，可参与组卷

**拒绝**:
1. 点击"拒绝"按钮
2. 确认操作
3. 题目状态变为 `rejected`，不参与组卷

#### 2.4 查看详情并编辑

点击"查看详情"按钮，进入详情页面。

#### 2.5 编辑题目内容

在详情页面可以编辑：
- **题干**: 题目内容
- **选项**: 各选项内容
- **正确答案**: 选择正确答案
- **解析**: 题目解析

**操作**:
1. 修改对应字段
2. 点击"保存并通过"或"仅保存"

#### 2.6 编辑知识点标签

**选择知识点**:
1. 点击"选择知识点"按钮
2. 展开知识点列表
3. 勾选相关知识节点
4. 再次点击按钮收起列表

**AI 重新分类**:
1. 点击"AI 重新分类"按钮
2. 系统调用 AI 分析题目内容
3. 自动选中匹配的知识点
4. 确认后保存

#### 2.7 保存并审核

详情页面提供多种保存方式：

**保存并通过**:
- 保存所有修改
- 自动审核通过
- 跳转回列表页

**仅保存**:
- 保存所有修改
- 保持待审核状态
- 留在当前页面

**仅通过**:
- 不保存修改
- 直接审核通过
- 跳转回列表页

**拒绝**:
- 不保存修改
- 直接审核拒绝
- 跳转回列表页

---

### 三、组卷功能

#### 3.1 组卷逻辑变更

**重要说明**:
- 只有 `review_status='approved'` 的题目才会被纳入组卷
- Word 导入的题目默认 `review_status='pending'`，需先审核通过
- 手动录入的题目默认 `review_status='approved'`，可直接组卷

#### 3.2 生成试卷

使用 API 生成试卷：

```bash
curl -X POST http://localhost:8000/api/v1/exams/generate \
  -H "Content-Type: application/json" \
  -d '{
    "name": "生物化学测试卷",
    "node_ids": ["biochem-02", "biochem-03"],
    "difficulty": "medium",
    "real_exam_ratio": 0.5,
    "total_questions": 10
  }'
```

**参数说明**:
- `name`: 试卷名称
- `node_ids`: 选中的知识节点 ID 列表
- `difficulty`: 整体难度（easy/medium/hard）
- `real_exam_ratio`: 真题覆盖率（0.0-1.0）
- `total_questions`: 总题目数

---

## 常见问题

### Q1: Word 导入失败怎么办？

**可能原因**:
1. 文件格式不是 .docx 或 .doc
2. Word 文件内容格式不规范
3. 文件损坏

**解决方法**:
1. 检查文件格式，确保是 .docx 或 .doc
2. 参考"Word 文件格式要求"，检查题目格式
3. 尝试另存为新文件后重新上传

---

### Q2: 导入的题目没有答案？

**原因**: Word 文件中没有识别到答案字段。

**解决方法**:
1. 在审核详情页手动填写答案
2. 修改 Word 文件，添加"答案：A"格式的答案行
3. 重新导入

---

### Q3: AI 分类不准确怎么办？

**解决方法**:
1. 在审核详情页手动修改知识点标签
2. 点击"AI 重新分类"按钮，让 AI 重新分析
3. 选择最合适的知识点标签

---

### Q4: 为什么组卷时没有包含某些题目？

**原因**: 题目未审核通过（`review_status='pending'` 或 `rejected`）。

**解决方法**:
1. 进入审核列表
2. 找到对应题目
3. 审核通过后即可参与组卷

---

### Q5: 如何查看所有题目（包括待审核）？

**方法**:
1. 使用 API: `GET /api/v1/review/list?keyword=xxx`
2. 直接查询数据库: `SELECT * FROM questions;`
3. 查看审核状态分布:
```sql
SELECT review_status, COUNT(*) as count
FROM questions
GROUP BY review_status;
```

---

### Q6: 如何批量审核？

**当前版本**:
- 暂不支持批量操作
- 需逐个审核

**未来规划**:
- 支持批量通过/拒绝
- 支持按文件批量审核

---

### Q7: 导入的题目重复了怎么办？

**系统行为**:
- 系统会自动去重（根据题干 + 选项组合）
- 重复题目会被标记为 `skipped`，不会重复导入

**手动去重**:
```sql
-- 查找重复题目
SELECT content, COUNT(*) as count
FROM questions
GROUP BY content
HAVING count > 1;

-- 删除重复题目（保留 ID 最小的）
DELETE FROM questions
WHERE id NOT IN (
    SELECT MIN(id) FROM questions GROUP BY content
);
```

---

### Q8: 如何恢复被拒绝的题目？

**方法**:
```sql
-- 将 rejected 改为 pending
UPDATE questions
SET review_status = 'pending'
WHERE id = 123;

-- 或直接改为 approved
UPDATE questions
SET review_status = 'approved'
WHERE id = 123;
```

或在代码中调用 API:
```bash
curl -X POST http://localhost:8000/api/v1/review/approve \
  -H "Content-Type: application/json" \
  -d '{"question_id": 123}'
```

---

## 数据库管理

### 查看审核状态分布

```sql
SELECT
    review_status,
    COUNT(*) as count
FROM questions
GROUP BY review_status;
```

### 查看来源文件分布

```sql
SELECT
    source_file,
    COUNT(*) as count
FROM questions
GROUP BY source_file
ORDER BY count DESC;
```

### 查看待审核题目数量

```sql
SELECT COUNT(*) as pending_count
FROM questions
WHERE review_status = 'pending';
```

### 批量更新审核状态

```sql
-- 将所有待审核题目改为已审核
UPDATE questions
SET review_status = 'approved'
WHERE review_status = 'pending';
```

---

## API 快速参考

### Word 导入

```bash
curl -X POST http://localhost:8000/api/v1/import/word \
  -F "file=@biology_questions.docx"
```

### 审核列表

```bash
curl http://localhost:8000/api/v1/review/list
```

### 审核通过

```bash
curl -X POST http://localhost:8000/api/v1/review/approve \
  -H "Content-Type: application/json" \
  -d '{"question_id": 123}'
```

### 审核拒绝

```bash
curl -X POST http://localhost:8000/api/v1/review/reject \
  -H "Content-Type: application/json" \
  -d '{"question_id": 123}'
```

### 更新题目

```bash
curl -X POST http://localhost:8000/api/v1/review/update \
  -H "Content-Type: application/json" \
  -d '{
    "question_id": 123,
    "content": "修改后的题干",
    "answer": "B",
    "node_ids": ["biochem-02"],
    "auto_approve": true
  }'
```

---

## 技术支持

如遇问题，请提供以下信息：
1. 错误截图
2. Word 文件示例（如有）
3. 操作步骤
4. 浏览器控制台错误信息

---

## 版本信息

- **当前版本**: v1.0.0-Phase1
- **发布日期**: 2026-06-02
- **功能范围**: Word 导入 + 人工审核基础功能
- **后续计划**: 题库分区管理、审核日志、批量操作