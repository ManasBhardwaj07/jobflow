package com.manasbhardwaj.jobflow.job.dto;

import com.manasbhardwaj.jobflow.common.enums.JobStatus;
import com.manasbhardwaj.jobflow.job.entity.JobRun;

import java.time.Instant;

/**
 * API response for a job run. Includes status, attempt info, and timestamps.
 */
public class JobRunResponse {

    private final Long id;
    private final Long jobId;
    private final Long scheduleId;
    private final JobStatus status;
    private final int attempt;
    private final String idempotencyKey;
    private final Instant nextRunAt;
    private final Instant startedAt;
    private final Instant finishedAt;

    public JobRunResponse(Long id, Long jobId, Long scheduleId, JobStatus status,
                          int attempt, String idempotencyKey, Instant nextRunAt,
                          Instant startedAt, Instant finishedAt) {
        this.id = id;
        this.jobId = jobId;
        this.scheduleId = scheduleId;
        this.status = status;
        this.attempt = attempt;
        this.idempotencyKey = idempotencyKey;
        this.nextRunAt = nextRunAt;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public static JobRunResponse from(JobRun run) {
        return new JobRunResponse(
                run.getId(),
                run.getJob().getId(),
                run.getSchedule() != null ? run.getSchedule().getId() : null,
                run.getStatus(),
                run.getAttempt(),
                run.getIdempotencyKey(),
                run.getNextRunAt(),
                run.getStartedAt(),
                run.getFinishedAt()
        );
    }

    public Long getId() { return id; }
    public Long getJobId() { return jobId; }
    public Long getScheduleId() { return scheduleId; }
    public JobStatus getStatus() { return status; }
    public int getAttempt() { return attempt; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Instant getNextRunAt() { return nextRunAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
}
