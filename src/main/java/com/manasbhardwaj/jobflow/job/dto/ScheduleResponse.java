package com.manasbhardwaj.jobflow.job.dto;

import com.manasbhardwaj.jobflow.job.entity.Schedule;

import java.time.Instant;

/**
 * API response for a schedule attached to a job.
 */
public class ScheduleResponse {

    private final Long id;
    private final Long jobId;
    private final String cronExpression;
    private final Instant runAt;
    private final String timezone;
    private final Boolean active;
    private final Instant createdAt;

    public ScheduleResponse(Long id, Long jobId, String cronExpression,
                             Instant runAt, String timezone, Boolean active,
                             Instant createdAt) {
        this.id = id;
        this.jobId = jobId;
        this.cronExpression = cronExpression;
        this.runAt = runAt;
        this.timezone = timezone;
        this.active = active;
        this.createdAt = createdAt;
    }

    public static ScheduleResponse from(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getJob().getId(),
                schedule.getCronExpression(),
                schedule.getRunAt(),
                schedule.getTimezone(),
                schedule.getActive(),
                schedule.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public Long getJobId() { return jobId; }
    public String getCronExpression() { return cronExpression; }
    public Instant getRunAt() { return runAt; }
    public String getTimezone() { return timezone; }
    public Boolean getActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
