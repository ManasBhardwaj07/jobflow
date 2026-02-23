package com.manasbhardwaj.jobflow.job.statemachine;

import com.manasbhardwaj.jobflow.common.enums.JobStatus;
import com.manasbhardwaj.jobflow.common.exception.IllegalStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Enforces the job run state machine. Every status change in the system
 * MUST go through {@link #transition(JobStatus, JobStatus)}.
 *
 * <p>Legal transitions:</p>
 * <ul>
 *   <li>PENDING → SCHEDULED</li>
 *   <li>SCHEDULED → RUNNING</li>
 *   <li>RUNNING → SUCCESS</li>
 *   <li>RUNNING → FAILED</li>
 *   <li>FAILED → RETRY_SCHEDULED</li>
 *   <li>FAILED → DEAD</li>
 *   <li>RETRY_SCHEDULED → RUNNING</li>
 * </ul>
 *
 * <p>All other transitions throw {@link IllegalStateTransitionException}.</p>
 */
@Component
public class JobStateMachine {

    private static final Map<JobStatus, Set<JobStatus>> TRANSITIONS;

    static {
        TRANSITIONS = new EnumMap<>(JobStatus.class);
        TRANSITIONS.put(JobStatus.PENDING,         EnumSet.of(JobStatus.SCHEDULED));
        TRANSITIONS.put(JobStatus.SCHEDULED,       EnumSet.of(JobStatus.RUNNING));
        TRANSITIONS.put(JobStatus.RUNNING,         EnumSet.of(JobStatus.SUCCESS, JobStatus.FAILED));
        TRANSITIONS.put(JobStatus.FAILED,          EnumSet.of(JobStatus.RETRY_SCHEDULED, JobStatus.DEAD));
        TRANSITIONS.put(JobStatus.RETRY_SCHEDULED, EnumSet.of(JobStatus.RUNNING));
        TRANSITIONS.put(JobStatus.SUCCESS,         EnumSet.noneOf(JobStatus.class));  // terminal
        TRANSITIONS.put(JobStatus.DEAD,            EnumSet.noneOf(JobStatus.class));  // terminal
    }

    /**
     * Validate and perform a state transition.
     *
     * @param current the current state
     * @param target  the desired next state
     * @return the target state (for chaining)
     * @throws IllegalStateTransitionException if the transition is not allowed
     */
    public JobStatus transition(JobStatus current, JobStatus target) {
        Set<JobStatus> allowed = TRANSITIONS.get(current);

        if (allowed == null || !allowed.contains(target)) {
            throw new IllegalStateTransitionException(current, target);
        }

        return target;
    }

    /**
     * Check whether a state is terminal (SUCCESS or DEAD).
     */
    public boolean isTerminal(JobStatus status) {
        Set<JobStatus> allowed = TRANSITIONS.get(status);
        return allowed != null && allowed.isEmpty();
    }
}
