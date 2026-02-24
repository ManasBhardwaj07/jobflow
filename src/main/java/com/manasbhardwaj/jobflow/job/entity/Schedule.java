package com.manasbhardwaj.jobflow.job.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "schedules")
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "cron_expression", length = 100)
    private String cronExpression;

    @Column(name = "run_at")
    private Instant runAt;

    @Column(nullable = false, length = 50)
    private String timezone = "UTC";

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Schedule() {
        // JPA only
    }

    /**
     * Create a cron-based schedule.
     */
    public static Schedule cron(Job job, String cronExpression, String timezone) {
        Schedule s = new Schedule();
        s.job = job;
        s.cronExpression = cronExpression;
        s.timezone = timezone;
        s.active = true;
        s.createdAt = Instant.now();
        return s;
    }

    /**
     * Create a one-time delayed schedule.
     */
    public static Schedule oneTime(Job job, Instant runAt, String timezone) {
        Schedule s = new Schedule();
        s.job = job;
        s.runAt = runAt;
        s.timezone = timezone;
        s.active = true;
        s.createdAt = Instant.now();
        return s;
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public Job getJob() {
        return job;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public Instant getRunAt() {
        return runAt;
    }

    public String getTimezone() {
        return timezone;
    }

    public Boolean getActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    // --- Setters (mutable fields only) ---

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public void setRunAt(Instant runAt) {
        this.runAt = runAt;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
