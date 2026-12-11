package com.example.insurance.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Beneficiary(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 60) String relationship,
        @Min(1) @Max(100) int percentage) {
}
