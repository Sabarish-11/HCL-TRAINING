package com.hcltraining.task.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TaskAssigneeUpdateRequest(
        @Positive(message = "Assignee ID must be positive when supplied")
        Long assigneeId,
        @NotNull(message = "Task version is required")
        @PositiveOrZero(message = "Task version must be zero or greater")
        Long version
) {
}
