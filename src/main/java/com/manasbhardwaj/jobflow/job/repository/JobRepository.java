package com.manasbhardwaj.jobflow.job.repository;

import com.manasbhardwaj.jobflow.job.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCreatedById(Long userId);

    List<Job> findByEnabledTrue();
}
