package com.example.optimizationworker.messaging;

/**
 * The request itself is wrong (e.g. no vehicles). Retrying cannot help, so the error handler
 * sends such messages to the dead-letter topic immediately, without retries.
 */
public class InvalidProblemException extends RuntimeException {
    public InvalidProblemException(String message) {
        super(message);
    }
}
