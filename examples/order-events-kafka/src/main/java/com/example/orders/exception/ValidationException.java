package com.example.orders.exception;

/**
 * Thrown for business-invalid events. Classified as non-retryable by the
 * {@code DefaultErrorHandler}, so these records go straight to the DLQ.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
