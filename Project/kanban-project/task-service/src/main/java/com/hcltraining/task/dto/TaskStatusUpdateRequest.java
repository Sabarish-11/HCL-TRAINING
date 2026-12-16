package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TaskStatusUpdateRequest(
        @NotNull(message = "Task status is required")
        TaskStatus status,
        @NotNull(message = "Task version is required")
        @PositiveOrZero(message = "Task version must be zero or greater")
        Long version
) {
}
