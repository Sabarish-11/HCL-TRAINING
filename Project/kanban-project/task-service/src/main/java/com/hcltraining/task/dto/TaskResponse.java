package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description="Task resource including project, workflow, assignment and optimistic-lock version.", example="{\"id\":501,\"projectId\":101,\"title\":\"Design login page\",\"description\":\"Create login UI\",\"status\":\"TODO\",\"priority\":\"HIGH\",\"assigneeId\":null,\"ownerUsername\":\"student1\",\"version\":0}")
public record TaskResponse(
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
