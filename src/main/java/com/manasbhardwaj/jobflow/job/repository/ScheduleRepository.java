package com.manasbhardwaj.jobflow.job.repository;

import com.manasbhardwaj.jobflow.job.entity.Schedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByJobId(Long jobId);

    Page<Schedule> findByJobId(Long jobId, Pageable pageable);

    List<Schedule> findByActiveTrue();
}
