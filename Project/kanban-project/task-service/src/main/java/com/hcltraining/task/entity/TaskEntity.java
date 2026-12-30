package com.hcltraining.task.entity;

import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "task")
public class TaskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private TaskPriority priority;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "owner_username", length = 100)
    private String ownerUsername;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected TaskEntity() {
    }

    public TaskEntity(Long projectId, String title, String description,
                      TaskStatus status, TaskPriority priority, Long assignedTo) {
        this(projectId, title, description, status, priority, assignedTo, null);
    }

    public TaskEntity(Long projectId, String title, String description,
                      TaskStatus status, TaskPriority priority, Long assignedTo,
                      String ownerUsername) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.assignedTo = assignedTo;
        this.ownerUsername = ownerUsername;
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskStatus getStatus() { return status; }
    public TaskPriority getPriority() { return priority; }
    public Long getAssignedTo() { return assignedTo; }
    public String getOwnerUsername() { return ownerUsername; }
    public Long getVersion() { return version; }

    public void update(String title, String description, TaskStatus status,
                       TaskPriority priority, Long assignedTo) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.assignedTo = assignedTo;
    }
}
