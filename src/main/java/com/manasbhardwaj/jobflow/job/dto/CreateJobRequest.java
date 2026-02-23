package com.manasbhardwaj.jobflow.job.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating a new job definition.
 */
public class CreateJobRequest {

    @NotBlank(message = "Job name is required")
    @Size(max = 255)
    private String name;

    @NotBlank(message = "Handler key is required")
    @Size(max = 100)
    private String handlerKey;

    private String payload;

    private Boolean enabled = true;

    @Valid
    private ScheduleRequest schedule;

    @Valid
    private RetryPolicyRequest retryPolicy;

    public CreateJobRequest() {
    }

    public String getName() {
        return name;
    }

    public String getHandlerKey() {
        return handlerKey;
    }

    public String getPayload() {
        return payload;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public ScheduleRequest getSchedule() {
        return schedule;
    }

    public RetryPolicyRequest getRetryPolicy() {
        return retryPolicy;
    }
}
