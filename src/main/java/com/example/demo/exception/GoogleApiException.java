package com.example.demo.exception;

/**
 * Thrown when the Google Books API returns a server-side error
 * (500, 502, 503, 504) or an unexpected client error.
 */
public class GoogleApiException extends RuntimeException {

    private final int statusCode;

    public GoogleApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    /**
     * @return the HTTP status code returned by the Google Books API
     */
    public int getStatusCode() {
        return statusCode;
    }
}
