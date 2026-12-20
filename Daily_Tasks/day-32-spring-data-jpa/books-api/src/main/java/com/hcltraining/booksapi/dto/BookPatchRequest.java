package com.hcltraining.booksapi.dto;

import com.hcltraining.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description="Partial update: omitted fields remain unchanged.", example="{\"price\":49.50}")
public record BookPatchRequest(
        @Schema(description="Replacement title", example="Effective Java, 4th Edition", maxLength=200)
        @Size(max=200,message="Title must be at most 200 characters") @Pattern(regexp=".*\\S.*",message="Title must not be blank when supplied") String title,
        @Schema(description="Replacement author", example="Joshua Bloch", maxLength=120)
        @Size(max=120,message="Author must be at most 120 characters") @Pattern(regexp=".*\\S.*",message="Author must not be blank when supplied") String author,
        @Schema(description="Replacement ISBN with valid checksum", example="9780134685991")
        @Pattern(regexp=".*\\S.*",message="ISBN must not be blank when supplied") @ValidIsbn String isbn,
        @Schema(description="Replacement positive price", example="49.50", minimum="0.0000001")
        @Positive(message="Price must be greater than zero") Double price
) {}
