package com.hcltraining.task.dto;

import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description="Assignee change with optimistic version token. A null assigneeId clears the assignment.", example="{\"assigneeId\":5,\"version\":3}")
public record TaskAssigneeUpdateRequest(
        @Positive(message = "Assignee ID must be positive when supplied")
        Long assigneeId,
        @NotNull(message = "Task version is required")
        @PositiveOrZero(message = "Task version must be zero or greater")
        Long version
) {
}
