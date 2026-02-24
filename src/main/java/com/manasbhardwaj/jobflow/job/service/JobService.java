package com.manasbhardwaj.jobflow.job.service;

import com.manasbhardwaj.jobflow.common.exception.ResourceNotFoundException;
import com.manasbhardwaj.jobflow.job.dto.CreateJobRequest;
import com.manasbhardwaj.jobflow.job.dto.UpdateJobRequest;
import com.manasbhardwaj.jobflow.job.entity.Job;
import com.manasbhardwaj.jobflow.job.entity.RetryPolicy;
import com.manasbhardwaj.jobflow.job.entity.Schedule;
import com.manasbhardwaj.jobflow.job.repository.JobRepository;
import com.manasbhardwaj.jobflow.job.repository.RetryPolicyRepository;
import com.manasbhardwaj.jobflow.job.repository.ScheduleRepository;
import com.manasbhardwaj.jobflow.user.entity.User;
import com.manasbhardwaj.jobflow.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@SuppressWarnings("null")
public class JobService {

    private final JobRepository jobRepository;
    private final ScheduleRepository scheduleRepository;
    private final RetryPolicyRepository retryPolicyRepository;
    private final UserRepository userRepository;

    public JobService(JobRepository jobRepository,
                      ScheduleRepository scheduleRepository,
                      RetryPolicyRepository retryPolicyRepository,
                      UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.scheduleRepository = scheduleRepository;
        this.retryPolicyRepository = retryPolicyRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a new job with optional schedule and retry policy.
     */
    @Transactional
    public Job createJob(@NonNull CreateJobRequest request, @NonNull Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Job job = new Job(
                request.getName(),
                request.getHandlerKey(),
                request.getPayload(),
                user
        );

        if (request.getEnabled() != null) {
            job.setEnabled(request.getEnabled());
        }

        job = jobRepository.save(job);

        // Attach schedule if provided
        if (request.getSchedule() != null) {
            var schedReq = request.getSchedule();
            Schedule schedule;
            if (schedReq.getCronExpression() != null && !schedReq.getCronExpression().isBlank()) {
                validateCron(schedReq.getCronExpression());
                schedule = Schedule.cron(job, schedReq.getCronExpression(),
                        schedReq.getTimezone() != null ? schedReq.getTimezone() : "UTC");
            } else if (schedReq.getRunAt() != null && !schedReq.getRunAt().isBlank()) {
                Instant runAt = Instant.parse(schedReq.getRunAt());
                schedule = Schedule.oneTime(job, runAt,
                        schedReq.getTimezone() != null ? schedReq.getTimezone() : "UTC");
            } else {
                throw new IllegalArgumentException("Schedule must have either cronExpression or runAt");
            }
            scheduleRepository.save(schedule);
        }

        // Attach retry policy if provided
        if (request.getRetryPolicy() != null) {
            var retryReq = request.getRetryPolicy();
            RetryPolicy policy = new RetryPolicy(
                    job,
                    retryReq.getMaxAttempts(),
                    retryReq.getInitialDelayMs(),
                    retryReq.getMultiplier(),
                    retryReq.getMaxDelayMs()
            );
            retryPolicyRepository.save(policy);
        }

        return job;
    }

    /**
     * Get all jobs (paginated). ADMIN sees all, USER sees only their own.
     */
    @Transactional(readOnly = true)
    public Page<Job> getJobs(@NonNull Long userId, @NonNull String role, Pageable pageable) {
        if ("ADMIN".equals(role)) {
            return jobRepository.findAll(pageable);
        }
        return jobRepository.findByCreatedById(userId, pageable);
    }

    /**
     * Get all jobs (non-paginated, kept for internal use).
     */
    @Transactional(readOnly = true)
    public List<Job> getJobs(@NonNull Long userId, @NonNull String role) {
        if ("ADMIN".equals(role)) {
            return jobRepository.findAll();
        }
        return jobRepository.findByCreatedById(userId);
    }

    /**
     * Get a single job by ID with ownership verification.
     * ADMIN can access any job; USER can only access their own.
     */
    @Transactional(readOnly = true)
    public Job getJob(@NonNull Long jobId, @NonNull Long userId, @NonNull String role) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        enforceOwnership(job, userId, role);
        return job;
    }

    /**
     * Get a single job by ID (internal use — no ownership check).
     */
    @Transactional(readOnly = true)
    public Job getJobInternal(@NonNull Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
    }

    /**
     * Verify the caller owns the job or is ADMIN.
     */
    private void enforceOwnership(Job job, Long userId, String role) {
        if ("ADMIN".equals(role)) {
            return;
        }
        if (job.getCreatedBy() == null || !job.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("You do not have access to this job");
        }
    }

    /**
     * Update a job definition with ownership check.
     */
    @Transactional
    public Job updateJob(@NonNull Long jobId, @NonNull UpdateJobRequest request,
                         @NonNull Long userId, @NonNull String role) {
        Job job = getJob(jobId, userId, role);

        if (request.getName() != null) {
            job.setName(request.getName());
        }
        if (request.getHandlerKey() != null) {
            job.setHandlerKey(request.getHandlerKey());
        }
        if (request.getPayload() != null) {
            job.setPayload(request.getPayload());
        }
        if (request.getEnabled() != null) {
            job.setEnabled(request.getEnabled());
        }

        return jobRepository.save(job);
    }

    /**
     * Soft-disable a job with ownership check.
     */
    @Transactional
    public void disableJob(@NonNull Long jobId, @NonNull Long userId, @NonNull String role) {
        Job job = getJob(jobId, userId, role);
        job.setEnabled(false);
        jobRepository.save(job);
    }

    /**
     * Validate a cron expression using Spring's built-in parser.
     */
    private void validateCron(String expression) {
        try {
            CronExpression.parse(expression);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid cron expression: " + expression);
        }
    }
}
