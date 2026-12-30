package com.hcltraining.task.dto;

import com.hcltraining.task.model.Task;

public final class TaskMapper {

    private TaskMapper() {
    }

    public static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.id(),
                task.projectId(),
                task.title(),
                task.description(),
                task.status(),
                task.priority(),
                task.assigneeId(),
                task.ownerUsername(),
                task.version()
        );
    }
}
