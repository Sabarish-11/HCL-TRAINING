package com.hcltraining.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A book in the catalog.", example = "{\"id\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"9780134685991\",\"price\":45.00}")
public record BookResponse(
        @Schema(example = "1")
        Long id,
        @Schema(example = "Effective Java")
        String title,
        @Schema(example = "Joshua Bloch")
        String author,
        @Schema(example = "9780134685991")
        String isbn,
        @Schema(example = "45.00")
        double price
) {
}
