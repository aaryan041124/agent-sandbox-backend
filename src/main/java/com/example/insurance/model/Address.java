package com.example.insurance.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Address(
        @NotBlank @Size(max = 120) String street,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "must be a 2-letter state code") String state,
        @NotBlank @Pattern(regexp = "^\\d{5}(-\\d{4})?$", message = "must be a valid ZIP code") String zip) {
}
