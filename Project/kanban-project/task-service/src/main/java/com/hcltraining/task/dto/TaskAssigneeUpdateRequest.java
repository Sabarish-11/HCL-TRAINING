package com.hcltraining.task.dto;

public record TaskAssigneeUpdateRequest(
        Long assigneeId,
        Long version
) {
}
