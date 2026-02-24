package com.manasbhardwaj.jobflow.common.exception;

/**
 * Thrown when authentication fails — bad credentials, unknown user, etc.
 * Mapped to HTTP 401 by {@link GlobalExceptionHandler}.
 */
public class AuthenticationFailedException extends RuntimeException {

    public AuthenticationFailedException(String message) {
        super(message);
    }
}
