package com.hcltraining.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name="ProblemDetail", description="Problem response returned by the task service.")
public record ProblemDetailResponse(
        @Schema(example="about:blank") String type,
        String title,
        Integer status,
        String detail,
        String instance,
        @Schema(description="Field-level validation messages", example="[{\"field\":\"title\",\"message\":\"Task title is required\"}]") List<FieldErrorResponse> fieldErrors
) {
    public record FieldErrorResponse(@Schema(example="title") String field, @Schema(example="Task title is required") String message) {}
}
