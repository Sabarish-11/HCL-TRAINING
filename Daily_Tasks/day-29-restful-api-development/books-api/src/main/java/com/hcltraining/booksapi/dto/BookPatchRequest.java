package com.hcltraining.booksapi.dto;

public record BookPatchRequest(
        String title,
        String author,
        String isbn,
        Double price
) {
}
