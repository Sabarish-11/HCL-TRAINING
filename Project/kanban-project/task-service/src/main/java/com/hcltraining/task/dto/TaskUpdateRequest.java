package com.hcltraining.task.dto;

import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.validation.FullReplacement;
import com.hcltraining.task.validation.PartialUpdate;
import com.hcltraining.task.validation.ValidTaskPatch;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@ValidTaskPatch(groups = PartialUpdate.class)
@Schema(description="PUT replacement requires title, description, status and priority. PATCH accepts selected fields. Both require the current version.", example="{\"title\":\"Updated login page\",\"description\":\"Responsive login UI\",\"status\":\"IN_PROGRESS\",\"priority\":\"URGENT\",\"version\":0}")
public record TaskUpdateRequest(
        @NotBlank(message = "Task title is required for PUT", groups = FullReplacement.class)
        @Pattern(regexp = ".*\\S.*", message = "Task title cannot be blank when supplied")
        @Size(max = 160, message = "Task title must be at most 160 characters")
        String title,
        @NotNull(message = "Task description is required for PUT", groups = FullReplacement.class)
        @Size(max = 2000, message = "Task description must be at most 2000 characters")
        String description,
        @NotNull(message = "Task status is required for PUT", groups = FullReplacement.class)
        TaskStatus status,
        @NotNull(message = "Task priority is required for PUT", groups = FullReplacement.class)
        TaskPriority priority,
        @NotNull(message = "Task version is required")
        @PositiveOrZero(message = "Task version must be zero or greater")
        Long version
) {
}
