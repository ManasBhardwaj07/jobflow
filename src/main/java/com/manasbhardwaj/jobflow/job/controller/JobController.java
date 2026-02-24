package com.manasbhardwaj.jobflow.job.controller;

import com.manasbhardwaj.jobflow.job.dto.CreateJobRequest;
import com.manasbhardwaj.jobflow.job.dto.JobResponse;
import com.manasbhardwaj.jobflow.job.dto.UpdateJobRequest;
import com.manasbhardwaj.jobflow.job.entity.Job;
import com.manasbhardwaj.jobflow.job.service.JobService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@SuppressWarnings("null")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    private String extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");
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
     * List jobs (paginated). ADMIN sees all, USER sees only their own.
     * Supports ?page=0&size=20&sort=createdAt,desc
     */
    @GetMapping
    public Page<JobResponse> listJobs(@PageableDefault(size = 20) Pageable pageable,
                                       Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);

        return jobService.getJobs(userId, role, pageable)
                .map(JobResponse::from);
    }

    /**
     * Get a single job by ID. Ownership enforced.
     */
    @GetMapping("/{id}")
    public JobResponse getJob(@PathVariable Long id, Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        return JobResponse.from(jobService.getJob(id, userId, role));
    }

    /**
     * Update a job definition. ADMIN only. Ownership enforced.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public JobResponse updateJob(@PathVariable Long id,
                                  @Valid @RequestBody UpdateJobRequest request,
                                  Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        return JobResponse.from(jobService.updateJob(id, request, userId, role));
    }

    /**
     * Soft-disable a job. ADMIN only. Ownership enforced.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void disableJob(@PathVariable Long id, Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        jobService.disableJob(id, userId, role);
    }
}
