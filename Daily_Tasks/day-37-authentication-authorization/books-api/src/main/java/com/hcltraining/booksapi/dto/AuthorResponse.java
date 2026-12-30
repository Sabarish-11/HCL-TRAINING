package com.hcltraining.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "An author represented in the current catalog.", example = "{\"id\":1,\"name\":\"Joshua Bloch\"}")
public record AuthorResponse(
        @Schema(example = "1")
        Long id,
        @Schema(example = "Joshua Bloch")
        String name
) {
}
