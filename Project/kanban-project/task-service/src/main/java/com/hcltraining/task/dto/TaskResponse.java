package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;

public record TaskResponse(
        Long id,
        Long projectId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Long assigneeId,
        Long version
) {
}
