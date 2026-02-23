package com.manasbhardwaj.jobflow.job.dto;

import com.manasbhardwaj.jobflow.job.entity.Job;

import java.time.Instant;

/**
 * API response for a job definition. Never exposes the full entity.
 */
public class JobResponse {

    private final Long id;
    private final String name;
    private final String handlerKey;
    private final String payload;
    private final Boolean enabled;
    private final Long createdBy;
    private final Instant createdAt;

    public JobResponse(Long id, String name, String handlerKey, String payload,
                       Boolean enabled, Long createdBy, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.handlerKey = handlerKey;
        this.payload = payload;
        this.enabled = enabled;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getName(),
                job.getHandlerKey(),
                job.getPayload(),
                job.getEnabled(),
                job.getCreatedBy() != null ? job.getCreatedBy().getId() : null,
                job.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getHandlerKey() { return handlerKey; }
    public String getPayload() { return payload; }
    public Boolean getEnabled() { return enabled; }
    public Long getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
