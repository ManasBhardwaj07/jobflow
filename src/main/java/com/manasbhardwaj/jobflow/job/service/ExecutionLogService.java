package com.manasbhardwaj.jobflow.job.service;

import com.manasbhardwaj.jobflow.common.enums.LogLevel;
import com.manasbhardwaj.jobflow.job.entity.ExecutionLog;
import com.manasbhardwaj.jobflow.job.entity.JobRun;
import com.manasbhardwaj.jobflow.job.repository.ExecutionLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for recording and querying execution logs.
 * Every state transition, retry decision, and handler output goes through here.
 */
@Service
public class ExecutionLogService {

    private final ExecutionLogRepository executionLogRepository;

    public ExecutionLogService(ExecutionLogRepository executionLogRepository) {
        this.executionLogRepository = executionLogRepository;
    }

    @Transactional
    public void log(JobRun jobRun, LogLevel level, String message) {
        ExecutionLog entry = new ExecutionLog(jobRun, level, message);
        executionLogRepository.save(entry);
    }

    public void info(JobRun jobRun, String message) {
        log(jobRun, LogLevel.INFO, message);
    }

    public void warn(JobRun jobRun, String message) {
        log(jobRun, LogLevel.WARN, message);
    }

    public void error(JobRun jobRun, String message) {
        log(jobRun, LogLevel.ERROR, message);
    }

    @Transactional(readOnly = true)
    public List<ExecutionLog> getLogsForRun(Long jobRunId) {
        return executionLogRepository.findByJobRunIdOrderByCreatedAtAsc(jobRunId);
    }

    /**
     * Get execution logs for a run (paginated).
     */
    @Transactional(readOnly = true)
    public Page<ExecutionLog> getLogsForRun(Long jobRunId, Pageable pageable) {
        return executionLogRepository.findByJobRunId(jobRunId, pageable);
    }
}
