package com.example.demo.exception;

/**
 * Thrown when a book cannot be found on the Google Books API
 * for the given volume ID.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String googleId) {
        super("No book found for Google volume ID: " + googleId);
    }
}
