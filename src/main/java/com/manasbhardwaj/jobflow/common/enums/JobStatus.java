package com.manasbhardwaj.jobflow.common.enums;

/**
 * All legal states for a job run.
 * Transitions are enforced by {@link com.manasbhardwaj.jobflow.job.statemachine.JobStateMachine}.
 *
 * <pre>
 * PENDING → SCHEDULED → RUNNING → SUCCESS
 *                         ↓
 *                       FAILED → RETRY_SCHEDULED → RUNNING
 *                         ↓
 *                        DEAD
 * </pre>
 */
public enum JobStatus {
    PENDING,
    SCHEDULED,
    RUNNING,
    SUCCESS,
    FAILED,
    RETRY_SCHEDULED,
    DEAD
}
