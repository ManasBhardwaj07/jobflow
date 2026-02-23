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
import org.springframework.lang.NonNull;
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
     * Get all jobs. ADMIN sees all, USER sees only their own.
     */
    public List<Job> getJobs(@NonNull Long userId, @NonNull String role) {
        if ("ADMIN".equals(role)) {
            return jobRepository.findAll();
        }
        return jobRepository.findByCreatedById(userId);
    }

    /**
     * Get a single job by ID.
     */
    public Job getJob(@NonNull Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
    }

    /**
     * Update a job definition.
     */
    @Transactional
    public Job updateJob(@NonNull Long jobId, @NonNull UpdateJobRequest request) {
        Job job = getJob(jobId);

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
     * Soft-disable a job (set enabled = false).
     */
    @Transactional
    public void disableJob(@NonNull Long jobId) {
        Job job = getJob(jobId);
        job.setEnabled(false);
        jobRepository.save(job);
    }
}
