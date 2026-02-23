package com.manasbhardwaj.jobflow.job.controller;

import com.manasbhardwaj.jobflow.job.dto.ExecutionLogResponse;
import com.manasbhardwaj.jobflow.job.dto.JobRunResponse;
import com.manasbhardwaj.jobflow.job.service.ExecutionLogService;
import com.manasbhardwaj.jobflow.job.service.JobRunService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@SuppressWarnings("null")
public class JobRunController {

    private final JobRunService jobRunService;
    private final ExecutionLogService executionLogService;

    public JobRunController(JobRunService jobRunService,
                             ExecutionLogService executionLogService) {
        this.jobRunService = jobRunService;
        this.executionLogService = executionLogService;
    }

    /**
     * Manually trigger a job run. ADMIN only.
     */
    @PostMapping("/jobs/{jobId}/trigger")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public JobRunResponse triggerJob(@PathVariable Long jobId) {
        return JobRunResponse.from(jobRunService.triggerJob(jobId));
    }

    /**
     * List all runs for a job.
     */
    @GetMapping("/jobs/{jobId}/runs")
    public List<JobRunResponse> listRuns(@PathVariable Long jobId) {
        return jobRunService.getRunsForJob(jobId).stream()
                .map(JobRunResponse::from)
                .toList();
    }

    /**
     * Get a single run by ID.
     */
    @GetMapping("/runs/{runId}")
    public JobRunResponse getRun(@PathVariable Long runId) {
        return JobRunResponse.from(jobRunService.getRun(runId));
    }

    /**
     * Get execution logs for a run.
     */
    @GetMapping("/runs/{runId}/logs")
    public List<ExecutionLogResponse> getLogsForRun(@PathVariable Long runId) {
        // Verify run exists
        jobRunService.getRun(runId);
        return executionLogService.getLogsForRun(runId).stream()
                .map(ExecutionLogResponse::from)
                .toList();
    }
}
