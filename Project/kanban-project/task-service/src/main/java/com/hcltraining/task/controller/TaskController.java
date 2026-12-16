package com.hcltraining.task.controller;

import com.hcltraining.task.dto.TaskServiceHealthResponse;
import com.hcltraining.task.dto.TaskServiceInfoResponse;
import com.hcltraining.task.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/tasks")
@Tag(name="Service", description="Application-level service health and information.")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/health")
    @Operation(summary="Task service health", description="Returns the task service's application health.")
    @ApiResponse(responseCode="200",description="Health status",content=@Content(schema=@Schema(implementation=TaskServiceHealthResponse.class),examples=@ExampleObject(value="{\"serviceName\":\"task-service\",\"status\":\"UP\"}")))
    public TaskServiceHealthResponse getHealth() {
        return taskService.getHealth();
    }

    @GetMapping("/info")
    @Operation(summary="Task service info", description="Returns service name and active Spring profile.")
    @ApiResponse(responseCode="200",description="Service information",content=@Content(schema=@Schema(implementation=TaskServiceInfoResponse.class),examples=@ExampleObject(value="{\"serviceName\":\"task-service\",\"activeProfile\":\"default\"}")))
    public TaskServiceInfoResponse getInfo() {
        return taskService.getInfo();
    }
}
