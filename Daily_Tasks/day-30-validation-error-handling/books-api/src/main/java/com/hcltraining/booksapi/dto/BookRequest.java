package com.hcltraining.booksapi.dto;

import com.hcltraining.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,
        @NotBlank(message = "Author is required")
        @Size(max = 120, message = "Author must be at most 120 characters")
        String author,
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,
        @Positive(message = "Price must be greater than zero")
        double price
) {
}
