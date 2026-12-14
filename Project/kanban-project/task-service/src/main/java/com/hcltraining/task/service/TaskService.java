package com.hcltraining.task.service;

import com.hcltraining.task.dto.TaskServiceHealthResponse;
import com.hcltraining.task.dto.TaskServiceInfoResponse;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private static final String SERVICE_NAME = "task-service";

    private final Environment environment;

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
}