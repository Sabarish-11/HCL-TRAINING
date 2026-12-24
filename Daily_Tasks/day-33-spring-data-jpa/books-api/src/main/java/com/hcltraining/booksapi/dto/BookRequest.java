package com.hcltraining.booksapi.dto;

import com.hcltraining.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description="Complete validated book used to create or replace a book.", example="{\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"9780134685991\",\"price\":45.00}")
public record BookRequest(
        @Schema(description="Book title", example="Effective Java", maxLength=200)
        @NotBlank(message="Title is required") @Size(max=200,message="Title must be at most 200 characters") String title,
        @Schema(description="Author display name", example="Joshua Bloch", maxLength=120)
        @NotBlank(message="Author is required") @Size(max=120,message="Author must be at most 120 characters") String author,
        @Schema(description="ISBN-10 or ISBN-13 with valid checksum", example="9780134685991")
        @NotBlank(message="ISBN is required") @ValidIsbn String isbn,
        @Schema(description="Positive catalog price", example="45.00", minimum="0.0000001")
        @Positive(message="Price must be greater than zero") double price
) {}
