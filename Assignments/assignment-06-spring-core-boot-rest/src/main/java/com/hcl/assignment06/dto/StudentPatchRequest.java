package com.hcl.assignment06.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Only supplied student fields are updated")
public record StudentPatchRequest(
        @Size(max = 50, message = "First name must be at most 50 characters")
        @Pattern(regexp = ".*\\S.*", message = "First name cannot be blank")
        @Schema(example = "Asha")
        String firstName,

        @Size(max = 50, message = "Last name must be at most 50 characters")
        @Pattern(regexp = ".*\\S.*", message = "Last name cannot be blank")
        @Schema(example = "Nair")
        String lastName,

        @Email(message = "Email must be a valid email address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        @Pattern(regexp = ".*\\S.*", message = "Email cannot be blank")
        @Schema(example = "asha.nair@example.com")
        String email,

        @Min(value = 16, message = "Age must be at least 16")
        @Max(value = 100, message = "Age must be at most 100")
        @Schema(example = "21", minimum = "16", maximum = "100")
        Integer age,

        @Size(max = 100, message = "Course must be at most 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Course cannot be blank")
        @Schema(example = "Software Engineering")
        String course) {
}
