-- ============================================
-- Database migration script: Phase 2 (Partitions + Review Logs)
-- Version: v2.0.0-phase2-fix
-- Date: 2026-06-03
-- Description: Add question_bank_partitions and review_logs tables
-- ============================================

-- Enable foreign keys
PRAGMA foreign_keys = ON;

-- ============================================
-- 1. Create question_bank_partitions table
-- ============================================

CREATE TABLE IF NOT EXISTS question_bank_partitions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    sort_order INTEGER DEFAULT 0,
    enabled BOOLEAN DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_partitions_enabled ON question_bank_partitions(enabled);
CREATE INDEX IF NOT EXISTS idx_partitions_sort ON question_bank_partitions(sort_order);

-- ============================================
-- 2. Create review_logs table
-- ============================================

CREATE TABLE IF NOT EXISTS review_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    question_id INTEGER NOT NULL,
    reviewer_id VARCHAR(100),
    reviewer_name VARCHAR(100),
    action VARCHAR(20) NOT NULL,
    old_data TEXT,
    new_data TEXT,
    reason TEXT,
    partition_id INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (partition_id) REFERENCES question_bank_partitions(id) ON DELETE SET NULL
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_review_logs_question_id ON review_logs(question_id);
CREATE INDEX IF NOT EXISTS idx_review_logs_action ON review_logs(action);
CREATE INDEX IF NOT EXISTS idx_review_logs_created_at ON review_logs(created_at);

-- ============================================
-- 3. Add partition_id column to questions table (if not exists)
-- ============================================

-- Check if column exists and add if not
-- Note: SQLite doesn't support IF NOT EXISTS for ALTER TABLE
-- We'll use a try-catch approach

-- Try to add partition_id column
ALTER TABLE questions ADD COLUMN partition_id INTEGER;

-- ============================================
-- 4. Insert initial partition data
-- ============================================

INSERT OR IGNORE INTO question_bank_partitions (id, name, description, sort_order) VALUES
(1, 'General', 'General biology competition question bank', 1),
(2, 'League', 'National league real exam questions', 2);

-- ============================================
-- 5. Migrate existing approved questions to partition 1
-- ============================================

UPDATE questions SET partition_id = 1 WHERE partition_id IS NULL AND review_status = 'approved';

-- ============================================
-- 6. Verify migration
-- ============================================

-- View partitions
SELECT * FROM question_bank_partitions;

-- View review logs count
SELECT COUNT(*) as log_count FROM review_logs;

-- View question partition distribution
SELECT partition_id, COUNT(*) as count FROM questions WHERE partition_id IS NOT NULL GROUP BY partition_id;