package com.manasbhardwaj.jobflow.job.service;

import com.manasbhardwaj.jobflow.common.enums.JobStatus;
import com.manasbhardwaj.jobflow.common.exception.ResourceNotFoundException;
import com.manasbhardwaj.jobflow.job.entity.Job;
import com.manasbhardwaj.jobflow.job.entity.JobRun;
import com.manasbhardwaj.jobflow.job.repository.JobRepository;
import com.manasbhardwaj.jobflow.job.repository.JobRunRepository;
import com.manasbhardwaj.jobflow.job.statemachine.JobStateMachine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@SuppressWarnings("null")
public class JobRunService {

    private final JobRunRepository jobRunRepository;
    private final JobRepository jobRepository;
    private final JobStateMachine stateMachine;
    private final ExecutionLogService logService;

    public JobRunService(JobRunRepository jobRunRepository,
                          JobRepository jobRepository,
                          JobStateMachine stateMachine,
                          ExecutionLogService logService) {
        this.jobRunRepository = jobRunRepository;
        this.jobRepository = jobRepository;
        this.stateMachine = stateMachine;
        this.logService = logService;
    }

    /**
     * Manually trigger a one-off job run. Creates a run in PENDING state,
     * transitions to SCHEDULED, and returns it.
     * The scheduler poller or async executor will pick it up.
     */
    @Transactional
    public JobRun triggerJob(@NonNull Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        if (!job.getEnabled()) {
            throw new IllegalArgumentException("Cannot trigger a disabled job");
        }

        String idempotencyKey = "manual-" + jobId + "-" + UUID.randomUUID();

        JobRun run = JobRun.create(job, null, idempotencyKey);
        run = jobRunRepository.save(run);

        // Transition PENDING → SCHEDULED (enforced by state machine)
        run.transitionTo(stateMachine, JobStatus.SCHEDULED);
        run = jobRunRepository.save(run);

        logService.info(run, "Job manually triggered. Status: SCHEDULED");

        return run;
    }

    /**
     * Get all runs for a job (paginated).
     */
    @Transactional(readOnly = true)
    public Page<JobRun> getRunsForJob(@NonNull Long jobId, Pageable pageable) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found: " + jobId);
        }
        return jobRunRepository.findByJobId(jobId, pageable);
    }

    /**
     * Get all runs for a job (non-paginated, kept for internal use).
     */
    @Transactional(readOnly = true)
    public List<JobRun> getRunsForJob(@NonNull Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found: " + jobId);
        }
        return jobRunRepository.findByJobId(jobId);
    }

    /**
     * Get a single run by ID.
     */
    @Transactional(readOnly = true)
    public JobRun getRun(@NonNull Long runId) {
        return jobRunRepository.findById(runId)
                .orElseThrow(() -> new ResourceNotFoundException("Job run not found: " + runId));
    }
}
