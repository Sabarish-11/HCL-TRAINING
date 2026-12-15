package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskStatus;

public record TaskStatusUpdateRequest(
        TaskStatus status,
        Long version
) {
}
