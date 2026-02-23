package com.manasbhardwaj.jobflow.job.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

/**
 * Request body for configuring a retry policy on a job.
 */
public class RetryPolicyRequest {

    @Min(value = 1, message = "Max attempts must be at least 1")
    private int maxAttempts = 3;

    @Positive(message = "Initial delay must be positive")
    private long initialDelayMs = 1000;

    @Positive(message = "Multiplier must be positive")
    private double multiplier = 2.0;

    @Positive(message = "Max delay must be positive")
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
