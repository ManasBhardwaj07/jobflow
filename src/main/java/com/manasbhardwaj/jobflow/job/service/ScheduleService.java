package com.manasbhardwaj.jobflow.job.service;

import com.manasbhardwaj.jobflow.common.exception.ResourceNotFoundException;
import com.manasbhardwaj.jobflow.job.dto.ScheduleRequest;
import com.manasbhardwaj.jobflow.job.entity.Job;
import com.manasbhardwaj.jobflow.job.entity.Schedule;
import com.manasbhardwaj.jobflow.job.repository.JobRepository;
import com.manasbhardwaj.jobflow.job.repository.ScheduleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@SuppressWarnings("null")
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final JobRepository jobRepository;

    public ScheduleService(ScheduleRepository scheduleRepository,
                            JobRepository jobRepository) {
        this.scheduleRepository = scheduleRepository;
        this.jobRepository = jobRepository;
    }

    /**
     * Attach a new schedule (cron or one-time) to a job.
     */
    @Transactional
    public Schedule createSchedule(@NonNull Long jobId, @NonNull ScheduleRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        Schedule schedule;
        if (request.getCronExpression() != null && !request.getCronExpression().isBlank()) {
            validateCron(request.getCronExpression());
            schedule = Schedule.cron(
                    job,
                    request.getCronExpression(),
                    request.getTimezone() != null ? request.getTimezone() : "UTC"
            );
        } else if (request.getRunAt() != null && !request.getRunAt().isBlank()) {
            Instant runAt = Instant.parse(request.getRunAt());
            schedule = Schedule.oneTime(
                    job,
                    runAt,
                    request.getTimezone() != null ? request.getTimezone() : "UTC"
            );
        } else {
            throw new IllegalArgumentException("Schedule must have either cronExpression or runAt");
        }

        return scheduleRepository.save(schedule);
    }

    /**
     * List all schedules for a job (paginated).
     */
    @Transactional(readOnly = true)
    public Page<Schedule> getSchedulesForJob(@NonNull Long jobId, Pageable pageable) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found: " + jobId);
        }
        return scheduleRepository.findByJobId(jobId, pageable);
    }

    /**
     * List all schedules for a job (non-paginated, kept for internal use).
     */
    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForJob(@NonNull Long jobId) {
        // Verify job exists
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found: " + jobId);
        }
        return scheduleRepository.findByJobId(jobId);
    }

    /**
     * Update a schedule.
     */
    @Transactional
    public Schedule updateSchedule(@NonNull Long scheduleId, @NonNull ScheduleRequest request) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found: " + scheduleId));

        if (request.getCronExpression() != null) {
            validateCron(request.getCronExpression());
            schedule.setCronExpression(request.getCronExpression());
            schedule.setRunAt(null);  // clear one-time if switching to cron
        }
        if (request.getRunAt() != null && !request.getRunAt().isBlank()) {
            schedule.setRunAt(Instant.parse(request.getRunAt()));
            schedule.setCronExpression(null);  // clear cron if switching to one-time
        }
        if (request.getTimezone() != null) {
            schedule.setTimezone(request.getTimezone());
        }

        return scheduleRepository.save(schedule);
    }

    /**
     * Deactivate a schedule (set active = false).
     */
    @Transactional
    public void deactivateSchedule(@NonNull Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found: " + scheduleId));
        schedule.setActive(false);
        scheduleRepository.save(schedule);
    }

    /**
     * Validate a cron expression using Spring's built-in parser.
     * Rejects invalid expressions before they reach the database.
     */
    private void validateCron(String expression) {
        try {
            CronExpression.parse(expression);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid cron expression: " + expression);
        }
    }
}
