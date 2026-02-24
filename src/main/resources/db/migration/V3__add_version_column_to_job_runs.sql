-- ============================================================
-- V3: Add optimistic locking version column to job_runs
--     Prevents concurrent state-transition race conditions
-- ============================================================

ALTER TABLE job_runs ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
