package com.hcltraining.booksapi.model;

public record Book(
        Long id,
        String title,
        String author,
        String isbn,
        double price
) {
}