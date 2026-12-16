package com.hcltraining.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(example="{\"serviceName\":\"task-service\",\"activeProfile\":\"default\"}")
public record TaskServiceInfoResponse(
        String serviceName,
        String activeProfile
) {
}
