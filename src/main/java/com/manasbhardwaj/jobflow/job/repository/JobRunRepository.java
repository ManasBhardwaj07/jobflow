package com.manasbhardwaj.jobflow.job.repository;

import com.manasbhardwaj.jobflow.common.enums.JobStatus;
import com.manasbhardwaj.jobflow.job.entity.JobRun;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JobRunRepository extends JpaRepository<JobRun, Long> {

    List<JobRun> findByJobId(Long jobId);

    Page<JobRun> findByJobId(Long jobId, Pageable pageable);

    List<JobRun> findByStatus(JobStatus status);

    Optional<JobRun> findByIdempotencyKey(String idempotencyKey);

    /**
     * Used by the scheduler poller to find retry-scheduled runs that are due.
     */
    List<JobRun> findByStatusAndNextRunAtBefore(JobStatus status, Instant now);
}
