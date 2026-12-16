package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskStatus;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description="Task status change with optimistic version token.", example="{\"status\":\"IN_PROGRESS\",\"version\":2}")
public record TaskStatusUpdateRequest(
        @NotNull(message = "Task status is required")
        TaskStatus status,
        @NotNull(message = "Task version is required")
        @PositiveOrZero(message = "Task version must be zero or greater")
        Long version
) {
}
