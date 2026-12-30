
package com.hcltraining.task.controller;

import com.hcltraining.task.dto.TaskAssigneeUpdateRequest;
import com.hcltraining.task.dto.TaskPageResponse;
import com.hcltraining.task.dto.TaskRequest;
import com.hcltraining.task.dto.TaskResponse;
import com.hcltraining.task.dto.TaskStatusUpdateRequest;
import com.hcltraining.task.dto.TaskUpdateRequest;
import com.hcltraining.task.dto.ProblemDetailResponse;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.service.TaskService;
import com.hcltraining.task.validation.FullReplacement;
import com.hcltraining.task.validation.PartialUpdate;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Tasks", description = "Project task management, workflow updates, and optimistic version checks.")
public class TaskResourceController {

    private final TaskService taskService;

    public TaskResourceController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Create a project task", description = "Creates a task in TODO status at version 0. The response includes a Location header.")
    @ApiResponses({@ApiResponse(responseCode="201",description="Task created",content=@Content(schema=@Schema(implementation=TaskResponse.class),examples=@ExampleObject(value="{\"id\":501,\"projectId\":101,\"title\":\"Design login page\",\"description\":\"Create login UI\",\"status\":\"TODO\",\"priority\":\"HIGH\",\"assigneeId\":null,\"version\":0}"))),@ApiResponse(responseCode="400",description="Invalid project ID, fields, or malformed JSON",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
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
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "List project tasks", description = "Lists tasks with optional status filtering and zero-based pagination. Page size is limited to 100.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Page returned",content=@Content(schema=@Schema(implementation=TaskPageResponse.class),examples=@ExampleObject(value="{\"content\":[{\"id\":501,\"projectId\":101,\"title\":\"Design login page\",\"description\":\"Create login UI\",\"status\":\"TODO\",\"priority\":\"HIGH\",\"assigneeId\":null,\"version\":0}],\"page\":0,\"size\":10,\"totalElements\":1,\"totalPages\":1}"))),@ApiResponse(responseCode="400",description="Invalid project, status, or pagination",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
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
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Get task within project", description = "Returns a task only when it belongs to the requested project.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Task returned",content=@Content(schema=@Schema(implementation=TaskResponse.class))),@ApiResponse(responseCode="400",description="Invalid project or task ID",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task missing or belongs to another project",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public TaskResponse getProjectTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {
        return taskService.getProjectTask(projectId, taskId);
    }

    @GetMapping("/tasks/{taskId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Get task by ID", description = "Returns one task by its identifier.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Task returned",content=@Content(schema=@Schema(implementation=TaskResponse.class))),@ApiResponse(responseCode="400",description="Invalid task ID",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task not found",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public TaskResponse getTask(@PathVariable Long taskId) {
        return taskService.getTask(taskId);
    }

    @PutMapping("/tasks/{taskId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Replace task", description = "Replaces editable fields. The current version is required; successful updates increment it.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Task replaced",content=@Content(schema=@Schema(implementation=TaskResponse.class))),@ApiResponse(responseCode="400",description="Invalid or incomplete request",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task not found",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="409",description="Expected version is stale",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public TaskResponse replaceTask(
            @PathVariable Long taskId,
            @Validated({Default.class, FullReplacement.class})
            @RequestBody TaskUpdateRequest request
    ) {
        return taskService.replaceTask(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Partially update task", description = "Updates supplied fields. At least one editable field and the current version are required.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Task updated",content=@Content(schema=@Schema(implementation=TaskResponse.class))),@ApiResponse(responseCode="400",description="Invalid or empty patch",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task not found",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="409",description="Expected version is stale",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public TaskResponse partiallyUpdateTask(
            @PathVariable Long taskId,
            @Validated({Default.class, PartialUpdate.class})
            @RequestBody TaskUpdateRequest request
    ) {
        return taskService.partiallyUpdateTask(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/status")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Update task status", description = "Changes workflow status and increments task version.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Status updated",content=@Content(schema=@Schema(implementation=TaskResponse.class))),@ApiResponse(responseCode="400",description="Invalid status or version",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task not found",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="409",description="Expected version is stale",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public TaskResponse updateTaskStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusUpdateRequest request
    ) {
        return taskService.updateTaskStatus(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/assignee")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Update task assignee", description = "Assigns a positive user ID or sends null to unassign. Requires current task version.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Assignee updated",content=@Content(schema=@Schema(implementation=TaskResponse.class))),@ApiResponse(responseCode="400",description="Invalid assignee ID or version",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task not found",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="409",description="Expected version is stale",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public TaskResponse updateTaskAssignee(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskAssigneeUpdateRequest request
    ) {
        return taskService.updateTaskAssignee(taskId, request);
    }

    @DeleteMapping("/tasks/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete task", description = "Permanently removes the task.")
    @ApiResponses({@ApiResponse(responseCode="204",description="Task deleted"),@ApiResponse(responseCode="400",description="Invalid task ID",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class))),@ApiResponse(responseCode="404",description="Task not found",content=@Content(mediaType="application/problem+json",schema=@Schema(implementation=ProblemDetailResponse.class)))})
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}
