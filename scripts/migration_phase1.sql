-- ============================================
-- 数据库迁移脚本：第一阶段（Word导入+人工审核）
-- 版本：v1.0.0-phase1
-- 日期：2026-06-02
-- 说明：新增审核状态和来源文件字段
-- ============================================

-- 启用外键约束
PRAGMA foreign_keys = ON;

-- ============================================
-- 1. questions 表新增字段
-- ============================================

-- 新增审核状态字段（默认 pending）
ALTER TABLE questions ADD COLUMN review_status VARCHAR(20) DEFAULT 'pending';

-- 新增来源文件字段（记录Word文件名）
ALTER TABLE questions ADD COLUMN source_file VARCHAR(255);

-- 创建审核状态索引
CREATE INDEX idx_questions_review_status ON questions(review_status);

-- 创建来源文件索引
CREATE INDEX idx_questions_source_file ON questions(source_file);

-- ============================================
-- 2. 现有数据兼容性处理
-- ============================================

-- 现有题目默认设置为已审核（假设历史数据已审核通过）
UPDATE questions SET review_status = 'approved' WHERE review_status = 'pending' OR review_status IS NULL;

-- ============================================
-- 3. 验证迁移
-- ============================================

-- 检查字段是否添加成功
SELECT
    "questions.review_status" as field_name,
    typeof(review_status) as field_type,
    COUNT(*) as non_null_count
FROM questions
WHERE review_status IS NOT NULL;

SELECT
    "questions.source_file" as field_name,
    typeof(source_file) as field_type,
    COUNT(*) as non_null_count
FROM questions
WHERE source_file IS NOT NULL;

-- 统计审核状态分布
SELECT
    review_status,
    COUNT(*) as count
FROM questions
GROUP BY review_status;

-- 查看前10条数据
SELECT
    id,
    SUBSTR(content, 1, 30) as content_preview,
    review_status,
    source_file,
    created_at
FROM questions
LIMIT 10;