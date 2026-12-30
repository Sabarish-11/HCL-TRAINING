package com.hcltraining.booksapi.exception;

public class BookHasBorrowingHistoryException extends RuntimeException {
    public BookHasBorrowingHistoryException(String message) {
        super(message);
    }
}
