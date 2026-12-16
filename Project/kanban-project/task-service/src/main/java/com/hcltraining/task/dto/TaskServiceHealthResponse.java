package com.hcltraining.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(example="{\"serviceName\":\"task-service\",\"status\":\"UP\"}")
public record TaskServiceHealthResponse(
        String serviceName,
        String status
) {
}
