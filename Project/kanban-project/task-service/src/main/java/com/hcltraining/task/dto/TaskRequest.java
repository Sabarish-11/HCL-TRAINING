package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 160, message = "Task title must be at most 160 characters")
        String title,
        @Size(max = 2000, message = "Task description must be at most 2000 characters")
        String description,
        @NotNull(message = "Task priority is required")
        TaskPriority priority
) {
}
