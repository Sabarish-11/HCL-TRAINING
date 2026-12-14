package com.hcltraining.task.dto;

public record TaskServiceInfoResponse(
        String serviceName,
        String activeProfile
) {
}