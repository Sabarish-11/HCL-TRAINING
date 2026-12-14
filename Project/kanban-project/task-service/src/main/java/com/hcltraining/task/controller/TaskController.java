package com.hcltraining.task.controller;

import com.hcltraining.task.dto.TaskServiceHealthResponse;
import com.hcltraining.task.dto.TaskServiceInfoResponse;
import com.hcltraining.task.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/health")
    public TaskServiceHealthResponse getHealth() {
        return taskService.getHealth();
    }

    @GetMapping("/info")
    public TaskServiceInfoResponse getInfo() {
        return taskService.getInfo();
    }
}