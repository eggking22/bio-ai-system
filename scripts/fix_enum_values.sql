-- 修复 Enum 字段的值（统一为小写）
-- 注意：cognitive_level 不需要 lower()，保持原样

UPDATE questions
SET review_status = lower(review_status)
WHERE review_status IS NOT NULL;

UPDATE questions
SET quality_level = lower(quality_level)
WHERE quality_level IS NOT NULL;

UPDATE questions
SET difficulty = lower(difficulty)
WHERE difficulty IS NOT NULL;

UPDATE questions
SET source = lower(source)
WHERE source IS NOT NULL;