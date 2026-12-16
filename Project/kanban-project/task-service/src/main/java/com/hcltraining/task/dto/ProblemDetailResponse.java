package com.hcltraining.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name="ProblemDetail", description="Problem response returned by the task service.", example="{\"type\":\"about:blank\",\"title\":\"Conflict\",\"status\":409,\"detail\":\"Task version conflict. Current version: 1\",\"instance\":\"/api/v1/tasks/501\"}")
public record ProblemDetailResponse(
        @Schema(example="about:blank") String type,
        @Schema(example="Request validation failed") String title,
        @Schema(example="400") Integer status,
        @Schema(example="One or more request fields are invalid.") String detail,
        @Schema(example="/api/v1/projects/101/tasks") String instance,
        @Schema(description="Field-level validation messages", example="[{\"field\":\"title\",\"message\":\"Task title is required\"}]") List<FieldErrorResponse> fieldErrors
) {
    public record FieldErrorResponse(@Schema(example="title") String field, @Schema(example="Task title is required") String message) {}
}
