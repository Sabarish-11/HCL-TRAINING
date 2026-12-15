package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskPriority;

public record TaskRequest(
        String title,
        String description,
        TaskPriority priority
) {
}
