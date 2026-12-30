package com.hcltraining.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "ProblemDetail", description = "RFC 9457 problem response used for invalid Books API requests.")
public record ProblemDetailResponse(
        @Schema(example = "about:blank") String type,
        @Schema(example = "Request validation failed") String title,
        @Schema(example = "400") Integer status,
        @Schema(example = "One or more request fields are invalid.") String detail,
        @Schema(example = "/api/books") String instance,
        @Schema(description = "Field-level validation messages", example = "[{\"field\":\"title\",\"message\":\"Title is required\"}]") List<FieldErrorResponse> fieldErrors
) {
    public record FieldErrorResponse(
            @Schema(example = "title") String field,
            @Schema(example = "Title is required") String message
    ) {}
}
