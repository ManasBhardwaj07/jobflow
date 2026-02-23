package com.manasbhardwaj.jobflow.job.dto;

import jakarta.validation.constraints.Size;

/**
 * Request body for updating an existing job definition.
 * All fields are optional — only non-null fields will be applied.
 */
public class UpdateJobRequest {

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @Size(max = 100, message = "Handler key must be at most 100 characters")
    private String handlerKey;

    private String payload;

    private Boolean enabled;

    public UpdateJobRequest() {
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
}
