package com.hcl.assignment10.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GradeRequest(
        @NotBlank String studentName,
        @NotNull List<Double> scores,
        @NotBlank String strategy) {
}
