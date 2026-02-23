package com.manasbhardwaj.jobflow.job.entity;

import com.manasbhardwaj.jobflow.common.enums.LogLevel;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "execution_logs")
public class ExecutionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_run_id", nullable = false)
    private JobRun jobRun;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private LogLevel level;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    protected ExecutionLog() {
        // JPA only
    }

    public ExecutionLog(JobRun jobRun, LogLevel level, String message) {
        this.jobRun = jobRun;
        this.level = level;
        this.message = message;
        this.createdAt = Instant.now();
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public JobRun getJobRun() {
        return jobRun;
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
