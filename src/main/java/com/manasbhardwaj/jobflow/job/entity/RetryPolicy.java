package com.manasbhardwaj.jobflow.job.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "retry_policy")
public class RetryPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false, unique = true)
    private Job job;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts = 3;

    @Column(name = "initial_delay_ms", nullable = false)
    private long initialDelayMs = 1000;

    @Column(nullable = false)
    private double multiplier = 2.0;

    @Column(name = "max_delay_ms", nullable = false)
    private long maxDelayMs = 60000;

    @Version
    @Column(nullable = false)
    private Long version;

    protected RetryPolicy() {
        // JPA only
    }

    public RetryPolicy(Job job, int maxAttempts, long initialDelayMs,
                        double multiplier, long maxDelayMs) {
        this.job = job;
        this.maxAttempts = maxAttempts;
        this.initialDelayMs = initialDelayMs;
        this.multiplier = multiplier;
        this.maxDelayMs = maxDelayMs;
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public Job getJob() {
        return job;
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

    // --- Setters ---

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public void setInitialDelayMs(long initialDelayMs) {
        this.initialDelayMs = initialDelayMs;
    }

    public void setMultiplier(double multiplier) {
        this.multiplier = multiplier;
    }

    public void setMaxDelayMs(long maxDelayMs) {
        this.maxDelayMs = maxDelayMs;
    }
}
