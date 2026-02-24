package com.manasbhardwaj.jobflow.job.controller;

import com.manasbhardwaj.jobflow.job.dto.ExecutionLogResponse;
import com.manasbhardwaj.jobflow.job.dto.JobRunResponse;
import com.manasbhardwaj.jobflow.job.service.ExecutionLogService;
import com.manasbhardwaj.jobflow.job.service.JobRunService;
import com.manasbhardwaj.jobflow.job.service.JobService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SuppressWarnings("null")
public class JobRunController {

    private final JobRunService jobRunService;
    private final ExecutionLogService executionLogService;
    private final JobService jobService;

    public JobRunController(JobRunService jobRunService,
                             ExecutionLogService executionLogService,
                             JobService jobService) {
        this.jobRunService = jobRunService;
        this.executionLogService = executionLogService;
        this.jobService = jobService;
    }

    private String extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");
    }

    /**
     * Manually trigger a job run. ADMIN only. Ownership enforced.
     */
    @PostMapping("/jobs/{jobId}/trigger")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public JobRunResponse triggerJob(@PathVariable Long jobId, Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        // Verify ownership before triggering
        jobService.getJob(jobId, userId, role);
        return JobRunResponse.from(jobRunService.triggerJob(jobId));
    }

    /**
     * List all runs for a job (paginated). Ownership enforced.
     * Supports ?page=0&size=20
     */
    @GetMapping("/jobs/{jobId}/runs")
    public Page<JobRunResponse> listRuns(@PathVariable Long jobId,
                                         @PageableDefault(size = 20) Pageable pageable,
                                         Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        // Verify ownership before listing runs
        jobService.getJob(jobId, userId, role);
        return jobRunService.getRunsForJob(jobId, pageable)
                .map(JobRunResponse::from);
    }

    /**
     * Get a single run by ID. Ownership enforced via parent job.
     */
    @GetMapping("/runs/{runId}")
    public JobRunResponse getRun(@PathVariable Long runId, Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        var run = jobRunService.getRun(runId);
        // Verify ownership through the parent job
        jobService.getJob(run.getJob().getId(), userId, role);
        return JobRunResponse.from(run);
    }

    /**
     * Get execution logs for a run (paginated). Ownership enforced via parent job.
     * Supports ?page=0&size=50
     */
    @GetMapping("/runs/{runId}/logs")
    public Page<ExecutionLogResponse> getLogsForRun(@PathVariable Long runId,
                                                     @PageableDefault(size = 50) Pageable pageable,
                                                     Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        String role = extractRole(auth);
        var run = jobRunService.getRun(runId);
        // Verify ownership through the parent job
        jobService.getJob(run.getJob().getId(), userId, role);
        return executionLogService.getLogsForRun(runId, pageable)
                .map(ExecutionLogResponse::from);
    }
}
