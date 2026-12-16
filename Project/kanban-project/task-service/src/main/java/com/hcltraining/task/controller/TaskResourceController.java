
package com.hcltraining.task.controller;

import com.hcltraining.task.dto.TaskAssigneeUpdateRequest;
import com.hcltraining.task.dto.TaskPageResponse;
import com.hcltraining.task.dto.TaskRequest;
import com.hcltraining.task.dto.TaskResponse;
import com.hcltraining.task.dto.TaskStatusUpdateRequest;
import com.hcltraining.task.dto.TaskUpdateRequest;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.service.TaskService;
import com.hcltraining.task.validation.FullReplacement;
import com.hcltraining.task.validation.PartialUpdate;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1")
public class TaskResourceController {

    private final TaskService taskService;

    public TaskResourceController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskRequest request
    ) {
        TaskResponse createdTask =
                taskService.createTask(projectId, request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/tasks/{taskId}")
                .buildAndExpand(createdTask.id())
                .toUri();

        return ResponseEntity.created(location).body(createdTask);
    }

    @GetMapping("/projects/{projectId}/tasks")
    public TaskPageResponse getProjectTasks(
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return taskService.getProjectTasks(projectId, status, page, size);
    }

    // Retrieve one task belonging to a specific project.
    @GetMapping("/projects/{projectId}/tasks/{taskId}")
    public TaskResponse getProjectTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {
        return taskService.getProjectTask(projectId, taskId);
    }

    @GetMapping("/tasks/{taskId}")
    public TaskResponse getTask(@PathVariable Long taskId) {
        return taskService.getTask(taskId);
    }

    @PutMapping("/tasks/{taskId}")
    public TaskResponse replaceTask(
            @PathVariable Long taskId,
            @Validated({Default.class, FullReplacement.class})
            @RequestBody TaskUpdateRequest request
    ) {
        return taskService.replaceTask(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}")
    public TaskResponse partiallyUpdateTask(
            @PathVariable Long taskId,
            @Validated({Default.class, PartialUpdate.class})
            @RequestBody TaskUpdateRequest request
    ) {
        return taskService.partiallyUpdateTask(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public TaskResponse updateTaskStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusUpdateRequest request
    ) {
        return taskService.updateTaskStatus(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/assignee")
    public TaskResponse updateTaskAssignee(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskAssigneeUpdateRequest request
    ) {
        return taskService.updateTaskAssignee(taskId, request);
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}
