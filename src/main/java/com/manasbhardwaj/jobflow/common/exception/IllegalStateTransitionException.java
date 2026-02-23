package com.manasbhardwaj.jobflow.common.exception;

import com.manasbhardwaj.jobflow.common.enums.JobStatus;

/**
 * Thrown when an illegal state transition is attempted on a job run.
 */
public class IllegalStateTransitionException extends RuntimeException {

    private final JobStatus from;
    private final JobStatus to;

    public IllegalStateTransitionException(JobStatus from, JobStatus to) {
        super("Illegal state transition: " + from + " → " + to);
        this.from = from;
        this.to = to;
    }

    public JobStatus getFrom() {
        return from;
    }

    public JobStatus getTo() {
        return to;
    }
}
