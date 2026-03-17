package com.example.demo.exception;

/**
 * Thrown when the Google Books API returns a volume whose data is
 * incomplete or invalid (e.g. missing title or volume info).
 */
public class InvalidBookDataException extends RuntimeException {

    public InvalidBookDataException(String reason) {
        super("Invalid book data from Google API: " + reason);
    }
}
