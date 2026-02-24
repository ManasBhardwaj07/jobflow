-- ============================================================
-- V4: Add @Version columns to mutable entities for optimistic locking
--     (job_runs already has version from V3)
-- ============================================================

ALTER TABLE jobs ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE schedules ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE retry_policy ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
