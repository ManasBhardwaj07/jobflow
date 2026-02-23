package com.manasbhardwaj.jobflow.job.dto;

import com.manasbhardwaj.jobflow.common.enums.LogLevel;
import com.manasbhardwaj.jobflow.job.entity.ExecutionLog;

import java.time.Instant;

/**
 * API response for an execution log entry.
 */
public class ExecutionLogResponse {

    private final Long id;
    private final Long jobRunId;
    private final LogLevel level;
    private final String message;
    private final Instant createdAt;

    public ExecutionLogResponse(Long id, Long jobRunId, LogLevel level,
                                 String message, Instant createdAt) {
        this.id = id;
        this.jobRunId = jobRunId;
        this.level = level;
        this.message = message;
        this.createdAt = createdAt;
    }

    public static ExecutionLogResponse from(ExecutionLog log) {
        return new ExecutionLogResponse(
                log.getId(),
                log.getJobRun().getId(),
                log.getLevel(),
                log.getMessage(),
                log.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public Long getJobRunId() { return jobRunId; }
    public LogLevel getLevel() { return level; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}
