package com.hcltraining.task.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description="Zero-based page of tasks and pagination totals.", example="{\"content\":[],\"page\":0,\"size\":10,\"totalElements\":0,\"totalPages\":0}")
public record TaskPageResponse(
        List<TaskResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
