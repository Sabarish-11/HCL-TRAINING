package com.hcltraining.task.service;

import com.hcltraining.task.dto.*;
import com.hcltraining.task.entity.TaskEntity;
import com.hcltraining.task.model.Task;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.repository.TaskRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.springframework.core.env.Environment;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {
    private static final String SERVICE_NAME = "task-service";
    private static final int MAX_PAGE_SIZE = 100;
    private final Environment environment;
    private final TaskRepository taskRepository;
    private final EntityManager entityManager;

    public TaskService(Environment environment, TaskRepository taskRepository,
                       EntityManager entityManager) {
        this.environment = environment;
        this.taskRepository = taskRepository;
        this.entityManager = entityManager;
    }

    public TaskServiceHealthResponse getHealth() {
        return new TaskServiceHealthResponse(SERVICE_NAME, "UP");
    }

    public TaskServiceInfoResponse getInfo() {
        String[] activeProfiles = environment.getActiveProfiles();
        return new TaskServiceInfoResponse(SERVICE_NAME,
                activeProfiles.length > 0 ? String.join(", ", activeProfiles) : "default");
    }

    @Transactional
    public TaskResponse createTask(Long projectId, TaskRequest request) {
        requireProjectId(projectId);
        if (request == null || request.title() == null || request.title().isBlank()
                || request.priority() == null) {
            throw badRequest("Task title and priority are required");
        }
        TaskEntity entity = taskRepository.saveAndFlush(new TaskEntity(projectId,
                request.title().trim(), request.description(), TaskStatus.TODO,
                request.priority(), null, currentUsername()));
        return TaskMapper.toResponse(toTask(entity));
    }

    @Transactional(readOnly = true)
    public TaskPageResponse getProjectTasks(Long projectId, TaskStatus status, int page, int size) {
        requireProjectId(projectId);
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw badRequest("Page must be non-negative and size must be between 1 and " + MAX_PAGE_SIZE);
        }
        PageRequest paging = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<TaskEntity> result;
        if (isAdmin()) {
            result = status == null
                    ? taskRepository.findByProjectId(projectId, paging)
                    : taskRepository.findByProjectIdAndStatus(projectId, status, paging);
        } else {
            String owner = currentUsername();
            result = status == null
                    ? taskRepository.findByProjectIdAndOwnerUsername(projectId, owner, paging)
                    : taskRepository.findByProjectIdAndStatusAndOwnerUsername(projectId, status, owner, paging);
        }
        return new TaskPageResponse(result.getContent().stream().map(this::toTask)
                .map(TaskMapper::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long taskId) {
        TaskEntity entity = findEntity(taskId);
        requireTaskAccess(entity);
        return TaskMapper.toResponse(toTask(entity));
    }

    @Transactional(readOnly = true)
    public TaskResponse getProjectTask(Long projectId, Long taskId) {
        requireProjectId(projectId);
        Task task = toTask(findEntity(taskId));
        requireTaskAccess(taskEntity(taskId));
        if (!task.projectId().equals(projectId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found in project: " + projectId);
        }
        return TaskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse replaceTask(Long taskId, TaskUpdateRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()
                || request.description() == null || request.status() == null || request.priority() == null) {
            throw badRequest("PUT requires title, description, status and priority");
        }
        return updateTask(taskId, request.version(), current -> new Task(current.id(), current.projectId(),
                request.title().trim(), request.description(), request.status(), request.priority(),
                current.assigneeId(), current.ownerUsername(), current.version()));
    }

    @Transactional
    public TaskResponse partiallyUpdateTask(Long taskId, TaskUpdateRequest request) {
        if (request == null) throw badRequest("Update request is required");
        if (request.title() == null && request.description() == null && request.status() == null && request.priority() == null)
            throw badRequest("At least one task field must be provided");
        if (request.title() != null && request.title().isBlank()) throw badRequest("Task title cannot be blank");
        return updateTask(taskId, request.version(), current -> new Task(current.id(), current.projectId(),
                request.title() == null ? current.title() : request.title().trim(),
                request.description() == null ? current.description() : request.description(),
                request.status() == null ? current.status() : request.status(),
                request.priority() == null ? current.priority() : request.priority(),
                current.assigneeId(), current.ownerUsername(), current.version()));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatusUpdateRequest request) {
        if (request == null || request.status() == null) throw badRequest("Task status is required");
        return updateTask(taskId, request.version(), current -> new Task(current.id(), current.projectId(),
                current.title(), current.description(), request.status(), current.priority(),
                current.assigneeId(), current.ownerUsername(), current.version()));
    }

    @Transactional
    public TaskResponse updateTaskAssignee(Long taskId, TaskAssigneeUpdateRequest request) {
        if (request == null) throw badRequest("Assignee update request is required");
        return updateTask(taskId, request.version(), current -> new Task(current.id(), current.projectId(),
                current.title(), current.description(), current.status(), current.priority(),
                request.assigneeId(), current.ownerUsername(), current.version()));
    }

    @Transactional
    public void deleteTask(Long taskId) {
        TaskEntity entity = findEntity(taskId);
        requireTaskAccess(entity);
        taskRepository.delete(entity);
    }

    private TaskResponse updateTask(Long taskId, Long expectedVersion,
                                    java.util.function.UnaryOperator<Task> updater) {
        if (taskId == null || taskId <= 0) throw badRequest("Task ID must be positive");
        if (expectedVersion == null || expectedVersion < 0) throw badRequest("A valid task version is required");
        TaskEntity entity = findEntity(taskId);
        requireTaskAccess(entity);
        if (!entity.getVersion().equals(expectedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Task version conflict. Reload the task and retry.");
        }
        Task updated = updater.apply(toTask(entity));
        boolean unchanged = entity.getTitle().equals(updated.title())
                && java.util.Objects.equals(entity.getDescription(), updated.description())
                && entity.getStatus() == updated.status()
                && entity.getPriority() == updated.priority()
                && java.util.Objects.equals(entity.getAssignedTo(), updated.assigneeId());
        entity.update(updated.title(), updated.description(), updated.status(), updated.priority(), updated.assigneeId());
        try {
            if (unchanged) {
                if (taskRepository.incrementVersionIfCurrent(taskId, expectedVersion) != 1) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Task version conflict. Reload the task and retry.");
                }
                entityManager.refresh(entity);
            }
            taskRepository.flush();
            return TaskMapper.toResponse(toTask(entity));
        } catch (OptimisticLockingFailureException | OptimisticLockException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Task version conflict. Reload the task and retry.", ex);
        }
    }

    private TaskEntity findEntity(Long taskId) {
        if (taskId == null || taskId <= 0) throw badRequest("Task ID must be positive");
        return taskRepository.findById(taskId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found: " + taskId));
    }

    private TaskEntity taskEntity(Long taskId) {
        return findEntity(taskId);
    }

    private void requireTaskAccess(TaskEntity entity) {
        if (isAdmin()) return;
        if (entity.getOwnerUsername() == null
                || !entity.getOwnerUsername().equals(currentUsername())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
    }

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null
                || authentication.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        return authentication.getName();
    }

    private Task toTask(TaskEntity entity) {
        return new Task(entity.getId(), entity.getProjectId(), entity.getTitle(), entity.getDescription(),
                entity.getStatus(), entity.getPriority(), entity.getAssignedTo(),
                entity.getOwnerUsername(), entity.getVersion());
    }

    private void requireProjectId(Long projectId) {
        if (projectId == null || projectId <= 0) throw badRequest("Project ID must be positive");
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
