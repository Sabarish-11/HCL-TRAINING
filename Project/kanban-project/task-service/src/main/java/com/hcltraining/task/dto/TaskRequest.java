package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description="Create a task. New tasks start in TODO at version 0.", example="{\"title\":\"Design login page\",\"description\":\"Create login UI\",\"priority\":\"HIGH\"}")
public record TaskRequest(
        @Schema(description="Required title", example="Design login page", maxLength=160)
        @NotBlank(message="Task title is required") @Size(max=160,message="Task title must be at most 160 characters") String title,
        @Schema(description="Optional task description", example="Create login UI", maxLength=2000)
        @Size(max=2000,message="Task description must be at most 2000 characters") String description,
        @Schema(description="Required priority", example="HIGH", allowableValues={"LOW","MEDIUM","HIGH","URGENT"})
        @NotNull(message="Task priority is required") TaskPriority priority
) {}
