package com.hcl.assignment08.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,
        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks must be at most 100")
        Integer marks
) {
}
