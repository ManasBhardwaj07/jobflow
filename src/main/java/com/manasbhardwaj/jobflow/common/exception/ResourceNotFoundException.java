package com.manasbhardwaj.jobflow.common.exception;

/**
 * Thrown when a requested resource (job, schedule, run, etc.) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
