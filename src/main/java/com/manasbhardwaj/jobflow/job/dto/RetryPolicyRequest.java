package com.manasbhardwaj.jobflow.job.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

/**
 * Request body for configuring a retry policy on a job.
 */
public class RetryPolicyRequest {

    @Min(value = 1, message = "Max attempts must be at least 1")
    @Max(value = 10, message = "Max attempts must not exceed 10")
    private int maxAttempts = 3;

    @Positive(message = "Initial delay must be positive")
    @Max(value = 3_600_000, message = "Initial delay must not exceed 1 hour (3600000 ms)")
    private long initialDelayMs = 1000;

    @Positive(message = "Multiplier must be positive")
    @Max(value = 10, message = "Multiplier must not exceed 10")
    private double multiplier = 2.0;

    @Positive(message = "Max delay must be positive")
    @Max(value = 86_400_000, message = "Max delay must not exceed 24 hours (86400000 ms)")
    private long maxDelayMs = 60000;

    public RetryPolicyRequest() {
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getInitialDelayMs() {
        return initialDelayMs;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public long getMaxDelayMs() {
        return maxDelayMs;
    }
}
