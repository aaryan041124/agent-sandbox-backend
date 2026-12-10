package com.example.insurance.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record Coverage(
        @NotBlank String planId,
        @Min(50_000) @Max(2_000_000) int coverageAmount,
        @Min(10) @Max(30) int termYears,
        boolean smoker) {
}
