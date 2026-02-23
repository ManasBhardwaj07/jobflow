package com.manasbhardwaj.jobflow.job.repository;

import com.manasbhardwaj.jobflow.job.entity.RetryPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RetryPolicyRepository extends JpaRepository<RetryPolicy, Long> {

    Optional<RetryPolicy> findByJobId(Long jobId);
}
