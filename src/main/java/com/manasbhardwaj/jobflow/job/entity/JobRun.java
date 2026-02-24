package com.manasbhardwaj.jobflow.job.entity;

import com.manasbhardwaj.jobflow.common.enums.JobStatus;
import com.manasbhardwaj.jobflow.job.statemachine.JobStateMachine;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "job_runs")
public class JobRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private JobStatus status;

    @Column(nullable = false)
    private int attempt;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(name = "next_run_at")
    private Instant nextRunAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    protected JobRun() {
        // JPA only
    }

    /**
     * Create a new job run in PENDING state.
     */
    public static JobRun create(Job job, Schedule schedule, String idempotencyKey) {
        JobRun run = new JobRun();
        run.job = job;
        run.schedule = schedule;
        run.status = JobStatus.PENDING;
        run.attempt = 0;
        run.idempotencyKey = idempotencyKey;
        return run;
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public Job getJob() {
        return job;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public JobStatus getStatus() {
        return status;
    }

    public int getAttempt() {
        return attempt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getNextRunAt() {
        return nextRunAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    // --- State mutators (used by executor/retry engine) ---

    /**
     * Validate and perform a state transition through the state machine.
     * This is the ONLY public way to change status.
     */
    public void transitionTo(JobStateMachine stateMachine, JobStatus target) {
        this.status = stateMachine.transition(this.status, target);
    }

    /**
     * Package-private — only for JPA hydration and internal factory methods.
     */
    void setStatus(JobStatus status) {
        this.status = status;
    }

    public void incrementAttempt() {
        this.attempt++;
    }

    public void setNextRunAt(Instant nextRunAt) {
        this.nextRunAt = nextRunAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }
}
