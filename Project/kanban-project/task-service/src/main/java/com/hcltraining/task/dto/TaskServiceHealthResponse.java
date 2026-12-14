package com.hcltraining.task.dto;

public record TaskServiceHealthResponse(
        String serviceName,
        String status
) {
}