-- ============================================
-- 数据库迁移脚本：第一阶段（修复版）
-- 版本：v1.0.0-phase1-fix
-- 日期：2026-06-02
-- 说明：新增审核状态和来源文件字段
-- ============================================

-- 启用外键约束
PRAGMA foreign_keys = ON;

-- ============================================
-- 1. 检查字段是否已存在
-- ============================================

-- 尝试添加 review_status 字段（如果不存在）
-- SQLite 不支持 IF NOT EXISTS，所以我们需要先检查
-- 这里直接执行，如果字段已存在会报错但继续执行
ALTER TABLE questions ADD COLUMN review_status VARCHAR(20) DEFAULT 'pending';

-- 尝试添加 source_file 字段
ALTER TABLE questions ADD COLUMN source_file VARCHAR(255);

-- ============================================
-- 2. 创建索引（如果不存在）
-- ============================================

-- 创建审核状态索引
CREATE INDEX IF NOT EXISTS idx_questions_review_status ON questions(review_status);

-- 创建来源文件索引
CREATE INDEX IF NOT EXISTS idx_questions_source_file ON questions(source_file);

-- ============================================
-- 3. 现有数据兼容性处理
-- ============================================

-- 现有题目默认设置为已审核（假设历史数据已审核通过）
UPDATE questions SET review_status = 'approved' WHERE review_status IS NULL OR review_status = 'pending';

-- ============================================
-- 4. 验证迁移
-- ============================================

-- 统计审核状态分布
SELECT review_status, COUNT(*) as count FROM questions GROUP BY review_status;