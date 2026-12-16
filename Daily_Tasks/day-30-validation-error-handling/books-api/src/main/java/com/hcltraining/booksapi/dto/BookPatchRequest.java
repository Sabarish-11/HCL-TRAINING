package com.hcltraining.booksapi.dto;

import com.hcltraining.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(
        @Size(max = 200, message = "Title must be at most 200 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank when supplied")
        String title,
        @Size(max = 120, message = "Author must be at most 120 characters")
        @Pattern(regexp = ".*\\S.*", message = "Author must not be blank when supplied")
        String author,
        @Pattern(regexp = ".*\\S.*", message = "ISBN must not be blank when supplied")
        @ValidIsbn
        String isbn,
        @Positive(message = "Price must be greater than zero")
        Double price
) {
}
