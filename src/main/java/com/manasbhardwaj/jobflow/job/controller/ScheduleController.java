package com.manasbhardwaj.jobflow.job.controller;

import com.manasbhardwaj.jobflow.job.dto.ScheduleRequest;
import com.manasbhardwaj.jobflow.job.dto.ScheduleResponse;
import com.manasbhardwaj.jobflow.job.entity.Schedule;
import com.manasbhardwaj.jobflow.job.service.ScheduleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SuppressWarnings("null")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * Attach a schedule to a job. ADMIN only.
     */
    @PostMapping("/jobs/{jobId}/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ScheduleResponse createSchedule(@PathVariable Long jobId,
                                            @Valid @RequestBody ScheduleRequest request) {
        Schedule schedule = scheduleService.createSchedule(jobId, request);
        return ScheduleResponse.from(schedule);
    }

    /**
     * List schedules for a job (paginated).
     * Supports ?page=0&size=20
     */
    @GetMapping("/jobs/{jobId}/schedules")
    public Page<ScheduleResponse> listSchedules(@PathVariable Long jobId,
                                                 @PageableDefault(size = 20) Pageable pageable) {
        return scheduleService.getSchedulesForJob(jobId, pageable)
                .map(ScheduleResponse::from);
    }

    /**
     * Update a schedule. ADMIN only.
     */
    @PutMapping("/schedules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ScheduleResponse updateSchedule(@PathVariable Long id,
                                            @Valid @RequestBody ScheduleRequest request) {
        return ScheduleResponse.from(scheduleService.updateSchedule(id, request));
    }

    /**
     * Deactivate a schedule. ADMIN only.
     */
    @DeleteMapping("/schedules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivateSchedule(@PathVariable Long id) {
        scheduleService.deactivateSchedule(id);
    }
}
