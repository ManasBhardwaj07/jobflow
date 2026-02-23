-- ============================================================
-- V2: Add schedules, retry_policy, execution_logs tables
--     Add FK constraints + indexes for production behavior
-- ============================================================

-- 1. Schedules table
CREATE TABLE schedules (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id          BIGINT NOT NULL,
    cron_expression VARCHAR(100) NULL,
    run_at          TIMESTAMP NULL,
    timezone        VARCHAR(50) NOT NULL DEFAULT 'UTC',
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_schedules_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

CREATE INDEX idx_schedules_active ON schedules(active);
CREATE INDEX idx_schedules_job_id ON schedules(job_id);

-- 2. Retry policy table
CREATE TABLE retry_policy (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id           BIGINT NOT NULL UNIQUE,
    max_attempts     INT NOT NULL DEFAULT 3,
    initial_delay_ms BIGINT NOT NULL DEFAULT 1000,
    multiplier       DOUBLE NOT NULL DEFAULT 2.0,
    max_delay_ms     BIGINT NOT NULL DEFAULT 60000,
    CONSTRAINT fk_retry_policy_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

-- 3. Add schedule_id column to job_runs
ALTER TABLE job_runs ADD COLUMN schedule_id BIGINT NULL;
ALTER TABLE job_runs ADD CONSTRAINT fk_job_runs_schedule FOREIGN KEY (schedule_id) REFERENCES schedules(id) ON DELETE SET NULL;

-- 4. Add missing FK constraints on existing tables
ALTER TABLE jobs ADD CONSTRAINT fk_jobs_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL;
ALTER TABLE job_runs ADD CONSTRAINT fk_job_runs_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE;

-- 5. Indexes for query patterns used by scheduler poller
CREATE INDEX idx_job_runs_status ON job_runs(status);
CREATE INDEX idx_job_runs_next_run_at ON job_runs(next_run_at);
CREATE INDEX idx_job_runs_status_next_run ON job_runs(status, next_run_at);
CREATE INDEX idx_job_runs_idempotency_key ON job_runs(idempotency_key);

-- 6. Execution logs table
CREATE TABLE execution_logs (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_run_id  BIGINT NOT NULL,
    level       VARCHAR(10) NOT NULL,
    message     TEXT NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_execution_logs_run FOREIGN KEY (job_run_id) REFERENCES job_runs(id) ON DELETE CASCADE
);

CREATE INDEX idx_execution_logs_run_id ON execution_logs(job_run_id);
