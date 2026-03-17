package com.example.demo.dto;

import java.time.LocalDateTime;

/**
 * Standard error response body returned by the
 * {@link com.example.demo.exception.GlobalExceptionHandler}.
 *
 * @param status    HTTP status code
 * @param message   human-readable error message
 * @param timestamp time the error occurred
 */
public record ErrorResponse(int status, String message, LocalDateTime timestamp) {

    /**
     * Convenience factory that stamps the current time automatically.
     */
    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, LocalDateTime.now());
    }
}
