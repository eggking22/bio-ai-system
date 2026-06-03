# Bug 修复报告：Jinja2 模板语法错误

## Bug 概述

**标题：** 题目详情页 Internal Server Error（Jinja2 模板语法错误）
**严重程度：** 高
**影响范围：** 所有题目的"查看详情"功能

## 错误信息

```
jinja2.exceptions.TemplateSyntaxError: Encountered unknown tag 'endif'. You probably made a nesting mistake. Jinja is expecting this tag, but currently looking for 'endfor' or 'else'. The innermost block that needs to be closed is 'for'.

File: app\templates\review_detail.html, line 113
```

## 根本原因

**Jinja2 模板标签嵌套错误**，`{% endif %}` 放在了 `{% for %}` 循环内部，导致标签不匹配。

### 错误代码（修复前）

```html
{% if question.all_nodes %}
    {% for node in question.all_nodes %}
    <div class="form-check">
        <input class="form-check-input node-checkbox-select" type="checkbox"
            value="{{ node.id }}"
            id="node-{{ node.id }}"
            {% for qn in question.nodes if qn.node_id == node.id %}checked{% endfor %}>
        <label class="form-check-label" for="node-{{ node.id }}">
            {{ node.name }} <small class="text-muted">({{ node.domain }})</small>
        </label>
    </div>
    {% endif %}  ❌ 错误：{% endif %} 应该在 {% endfor %} 之后
{% endif %}
```

### 正确代码（修复后）

```html
{% if question.all_nodes %}
    {% for node in question.all_nodes %}
    <div class="form-check">
        <input class="form-check-input node-checkbox-select" type="checkbox"
            value="{{ node.id }}"
            id="node-{{ node.id }}"
            {% for qn in question.nodes if qn.node_id == node.id %}checked{% endfor %}>
        <label class="form-check-label" for="node-{{ node.id }}">
            {{ node.name }} <small class="text-muted">({{ node.domain }})</small>
        </label>
    </div>
    {% endfor %}  ✅ 正确：先关闭 for 循环
{% endif %}
```

## 修复内容

**文件：** `app/templates/review_detail.html`
**行号：** 113
**修改：** 将 `{% endif %}` 移到 `{% for %}` 循环之后

## 修复步骤

1. 打开 `app/templates/review_detail.html`
2. 找到第 113 行（知识点选择器部分）
3. 将 `{% endif %}` 移到 `{% for %}` 循环之后
4. 保存文件

## 验证方法

1. 重启服务：`uvicorn app.main:app --reload`
2. 访问审核列表：`http://localhost:8000/api/v1/review/list-page`
3. 点击任意题目的"查看详情"
4. **预期结果：** 正常显示详情页，HTTP 200

## 关键文件路径

- **模板文件：** `app/templates/review_detail.html`
- **路由文件：** `app/routers/review.py` (第 91 行：`review_detail_page` 函数)
- **服务文件：** `app/services/review_service.py` (第 106 行：`get_question_detail` 方法)

## Debug 过程

### 步骤 1：确认错误来源
- 从日志中发现是 Jinja2 模板编译错误
- 错误发生在模板渲染阶段，不是后端逻辑错误

### 步骤 2：定位错误位置
- 日志显示：`app\templates\review_detail.html, line 113`
- 错误类型：`TemplateSyntaxError`
- 错误信息：期望 `endfor` 或 `else`，但遇到了 `endif`

### 步骤 3：分析模板结构
- 查看第 113 行附近的代码
- 发现 `{% endif %}` 放在了 `{% for %}` 循环内部
- Jinja2 要求标签必须正确嵌套

### 步骤 4：修复并验证
- 调整标签顺序
- 重启服务测试

## 相关背景

这是一个**独立的 bug**，与之前的 SQLAlchemy Enum → String 迁移无关。

### 之前的 Enum 修复

在修复此问题之前，系统已经完成了 SQLAlchemy Enum 到 String 的迁移：

1. **问题：** SQLAlchemy Enum 在 SQLite 上存储和查询的值不一致
   - 存储：`.value`（小写 `'pending'`）
   - 查询：`.name`（大写 `'PENDING'`）
   - 结果：永远匹配不上

2. **解决方案：** 将所有 Enum 字段改为 String 类型
   - 修改 `app/models/question.py`
   - 新增 `enum_or_str()` 兼容函数
   - 修复所有 `.value` 调用
   - 修复所有枚举常量（如 `ReviewStatus.APPROVED` → `"approved"`）

3. **修复文件：**
   - `app/models/question.py` - 模型定义 + `to_dict()` 方法
   - `app/services/review_service.py` - 审核服务
   - `app/services/exam_service.py` - 组卷服务
   - `app/services/partition_service.py` - 分区服务
   - `app/routers/exams.py` - 考试路由
   - `app/routers/import_router.py` - 导入路由
   - `app/routers/word_import.py` - Word 导入路由

## 修复状态

- ✅ Jinja2 模板语法错误已修复
- ✅ Enum → String 迁移已完成
- ✅ 列表页正常工作
- ⏳ 详情页待验证

## 下一步

重启服务并测试详情页功能。

---

**修复日期：** 2026-06-04
**修复人：** AI Assistant
**版本：** bio-ai-system v0.2.1