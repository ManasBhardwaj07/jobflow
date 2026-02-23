package com.manasbhardwaj.jobflow.job.dto;

import jakarta.validation.constraints.Size;

/**
 * Request body for creating or updating a schedule on a job.
 */
public class ScheduleRequest {

    @Size(max = 100)
    private String cronExpression;

    private String runAt;  // ISO-8601 instant string

    @Size(max = 50)
    private String timezone = "UTC";

    public ScheduleRequest() {
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public String getRunAt() {
        return runAt;
    }

    public String getTimezone() {
        return timezone;
    }
}
