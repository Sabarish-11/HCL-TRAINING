package com.hcltraining.booksapi.dto;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        double price
) {
}