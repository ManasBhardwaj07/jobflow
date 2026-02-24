package com.manasbhardwaj.jobflow.job.repository;

import com.manasbhardwaj.jobflow.job.entity.ExecutionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long> {

    List<ExecutionLog> findByJobRunIdOrderByCreatedAtAsc(Long jobRunId);

    Page<ExecutionLog> findByJobRunId(Long jobRunId, Pageable pageable);
}
