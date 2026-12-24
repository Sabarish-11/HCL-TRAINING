package com.hcltraining.booksapi.exception;

public class BookConflictException extends RuntimeException {
    public BookConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
