package com.hcltraining.task.model;

public record Task(
        Long id,
        Long projectId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Long assigneeId,
        String ownerUsername,
        Long version
) {
}
