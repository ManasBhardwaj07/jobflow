package com.manasbhardwaj.jobflow.job.controller;

import com.manasbhardwaj.jobflow.job.dto.CreateJobRequest;
import com.manasbhardwaj.jobflow.job.dto.JobResponse;
import com.manasbhardwaj.jobflow.job.dto.UpdateJobRequest;
import com.manasbhardwaj.jobflow.job.entity.Job;
import com.manasbhardwaj.jobflow.job.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@SuppressWarnings("null")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    /**
     * Create a new job definition. ADMIN only.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public JobResponse createJob(@Valid @RequestBody CreateJobRequest request,
                                  Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        Job job = jobService.createJob(request, userId);
        return JobResponse.from(job);
    }

    /**
     * List jobs. ADMIN sees all, USER sees only their own.
     */
    @GetMapping
    public List<JobResponse> listJobs(Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");

        return jobService.getJobs(userId, role).stream()
                .map(JobResponse::from)
                .toList();
    }

    /**
     * Get a single job by ID.
     */
    @GetMapping("/{id}")
    public JobResponse getJob(@PathVariable Long id) {
        return JobResponse.from(jobService.getJob(id));
    }

    /**
     * Update a job definition. ADMIN only.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public JobResponse updateJob(@PathVariable Long id,
                                  @Valid @RequestBody UpdateJobRequest request) {
        return JobResponse.from(jobService.updateJob(id, request));
    }

    /**
     * Soft-disable a job. ADMIN only.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void disableJob(@PathVariable Long id) {
        jobService.disableJob(id);
    }
}
