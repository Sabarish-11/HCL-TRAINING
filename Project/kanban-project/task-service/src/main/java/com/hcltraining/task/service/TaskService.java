
package com.hcltraining.task.service;

import com.hcltraining.task.dto.TaskAssigneeUpdateRequest;
import com.hcltraining.task.dto.TaskPageResponse;
import com.hcltraining.task.dto.TaskRequest;
import com.hcltraining.task.dto.TaskResponse;
import com.hcltraining.task.dto.TaskServiceHealthResponse;
import com.hcltraining.task.dto.TaskServiceInfoResponse;
import com.hcltraining.task.dto.TaskStatusUpdateRequest;
import com.hcltraining.task.dto.TaskUpdateRequest;
import com.hcltraining.task.dto.TaskMapper;
import com.hcltraining.task.model.Task;
import com.hcltraining.task.model.TaskStatus;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class TaskService {

    private static final String SERVICE_NAME = "task-service";
    private static final int MAX_PAGE_SIZE = 100;

    private final Environment environment;
    private final ConcurrentHashMap<Long, Task> tasks =
            new ConcurrentHashMap<>();
    private final AtomicLong taskIdGenerator = new AtomicLong(500);

    public TaskService(Environment environment) {
        this.environment = environment;
    }

    public TaskServiceHealthResponse getHealth() {
        return new TaskServiceHealthResponse(
                SERVICE_NAME,
                "UP"
        );
    }

    public TaskServiceInfoResponse getInfo() {
        String[] activeProfiles = environment.getActiveProfiles();

        String activeProfile = activeProfiles.length > 0
                ? String.join(", ", activeProfiles)
                : "default";

        return new TaskServiceInfoResponse(
                SERVICE_NAME,
                activeProfile
        );
    }

    public TaskResponse createTask(Long projectId, TaskRequest request) {
        if (projectId == null || projectId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project ID must be positive"
            );
        }

        if (request == null
                || request.title() == null
                || request.title().isBlank()
                || request.priority() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title and priority are required"
            );
        }

        Long id = taskIdGenerator.incrementAndGet();

        Task task = new Task(
                id,
                projectId,
                request.title().trim(),
                request.description(),
                TaskStatus.TODO,
                request.priority(),
                null,
                0L
        );

        tasks.put(id, task);

        return TaskMapper.toResponse(task);
    }

    public TaskPageResponse getProjectTasks(
            Long projectId,
            TaskStatus status,
            int page,
            int size
    ) {
        if (projectId == null || projectId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project ID must be positive"
            );
        }

        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and "
                            + MAX_PAGE_SIZE
            );
        }

        List<Task> matchingTasks = tasks.values().stream()
                .filter(task -> task.projectId().equals(projectId))
                .filter(task -> status == null || task.status() == status)
                .sorted(Comparator.comparing(Task::id))
                .toList();

        long totalElements = matchingTasks.size();

        int totalPages = totalElements == 0
                ? 0
                : (int) Math.ceil((double) totalElements / size);

        int start = (int) Math.min((long) page * size, totalElements);
        int end = (int) Math.min((long) start + size, totalElements);

        List<TaskResponse> content = matchingTasks.subList(start, end)
                .stream()
                .map(TaskMapper::toResponse)
                .toList();

        return new TaskPageResponse(
                content,
                page,
                size,
                totalElements,
                totalPages
        );
    }

    public TaskResponse getTask(Long taskId) {
        return TaskMapper.toResponse(findTask(taskId));
    }

    // Retrieve a task only when it belongs to the specified project.
    public TaskResponse getProjectTask(Long projectId, Long taskId) {
        if (projectId == null || projectId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project ID must be positive"
            );
        }

        Task task = findTask(taskId);

        if (!task.projectId().equals(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task not found in project: " + projectId
            );
        }

        return TaskMapper.toResponse(task);
    }

    public TaskResponse replaceTask(
            Long taskId,
            TaskUpdateRequest request
    ) {
        if (request == null
                || request.title() == null
                || request.title().isBlank()
                || request.description() == null
                || request.status() == null
                || request.priority() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "PUT requires title, description, status and priority"
            );
        }

        return TaskMapper.toResponse(updateTask(
                taskId,
                request.version(),
                current -> new Task(
                        current.id(),
                        current.projectId(),
                        request.title().trim(),
                        request.description(),
                        request.status(),
                        request.priority(),
                        current.assigneeId(),
                        current.version() + 1
                )
        ));
    }

    public TaskResponse partiallyUpdateTask(
            Long taskId,
            TaskUpdateRequest request
    ) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Update request is required"
            );
        }

        if (request.title() == null
                && request.description() == null
                && request.status() == null
                && request.priority() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one task field must be provided"
            );
        }

        if (request.title() != null && request.title().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title cannot be blank"
            );
        }

        return TaskMapper.toResponse(updateTask(
                taskId,
                request.version(),
                current -> new Task(
                        current.id(),
                        current.projectId(),
                        request.title() == null
                                ? current.title()
                                : request.title().trim(),
                        request.description() == null
                                ? current.description()
                                : request.description(),
                        request.status() == null
                                ? current.status()
                                : request.status(),
                        request.priority() == null
                                ? current.priority()
                                : request.priority(),
                        current.assigneeId(),
                        current.version() + 1
                )
        ));
    }

    public TaskResponse updateTaskStatus(
            Long taskId,
            TaskStatusUpdateRequest request
    ) {
        if (request == null || request.status() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task status is required"
            );
        }

        return TaskMapper.toResponse(updateTask(
                taskId,
                request.version(),
                current -> new Task(
                        current.id(),
                        current.projectId(),
                        current.title(),
                        current.description(),
                        request.status(),
                        current.priority(),
                        current.assigneeId(),
                        current.version() + 1
                )
        ));
    }

    public TaskResponse updateTaskAssignee(
            Long taskId,
            TaskAssigneeUpdateRequest request
    ) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assignee update request is required"
            );
        }

        return TaskMapper.toResponse(updateTask(
                taskId,
                request.version(),
                current -> new Task(
                        current.id(),
                        current.projectId(),
                        current.title(),
                        current.description(),
                        current.status(),
                        current.priority(),
                        request.assigneeId(),
                        current.version() + 1
                )
        ));
    }

    public void deleteTask(Long taskId) {
        if (taskId == null || taskId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task ID must be positive"
            );
        }

        Task removed = tasks.remove(taskId);

        if (removed == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task not found: " + taskId
            );
        }
    }

    private Task findTask(Long taskId) {
        if (taskId == null || taskId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task ID must be positive"
            );
        }

        Task task = tasks.get(taskId);

        if (task == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task not found: " + taskId
            );
        }

        return task;
    }

    private Task updateTask(
            Long taskId,
            Long expectedVersion,
            java.util.function.UnaryOperator<Task> updater
    ) {
        if (taskId == null || taskId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task ID must be positive"
            );
        }

        if (expectedVersion == null || expectedVersion < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid task version is required"
            );
        }

        AtomicReference<Task> updatedTask = new AtomicReference<>();

        tasks.compute(taskId, (id, current) -> {
            if (current == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + taskId
                );
            }

            if (!current.version().equals(expectedVersion)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Task version conflict. Current version: "
                                + current.version()
                );
            }

            Task updated = updater.apply(current);
            updatedTask.set(updated);
            return updated;
        });

        return updatedTask.get();
    }
}
