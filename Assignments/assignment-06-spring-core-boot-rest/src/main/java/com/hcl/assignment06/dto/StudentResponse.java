package com.hcl.assignment06.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student record returned by the service")
public record StudentResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Asha") String firstName,
        @Schema(example = "Nair") String lastName,
        @Schema(example = "asha.nair@example.com") String email,
        @Schema(example = "20") int age,
        @Schema(example = "Computer Science") String course) {
}
