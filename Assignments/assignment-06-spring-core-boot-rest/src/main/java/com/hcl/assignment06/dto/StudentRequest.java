package com.hcl.assignment06.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Student details used to create or replace a student")
public record StudentRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must be at most 50 characters")
        @Schema(example = "Asha")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must be at most 50 characters")
        @Schema(example = "Nair")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        @Schema(example = "asha.nair@example.com")
        String email,

        @NotNull(message = "Age is required")
        @Min(value = 16, message = "Age must be at least 16")
        @Max(value = 100, message = "Age must be at most 100")
        @Schema(example = "20", minimum = "16", maximum = "100")
        Integer age,

        @NotBlank(message = "Course is required")
        @Size(max = 100, message = "Course must be at most 100 characters")
        @Schema(example = "Computer Science")
        String course) {
}
