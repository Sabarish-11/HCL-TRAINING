package com.hcltraining.booksapi.dto;

public record BookRequest(
        String title,
        String author,
        String isbn,
        double price
) {
}