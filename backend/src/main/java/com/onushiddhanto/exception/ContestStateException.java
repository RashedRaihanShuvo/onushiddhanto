package com.onushiddhanto.exception;

/**
 * Thrown when a contest operation is invalid for the contest's current status.
 * Maps to HTTP 409 Conflict.
 */
public class ContestStateException extends RuntimeException {

    public ContestStateException(String message) {
        super(message);
    }
}
