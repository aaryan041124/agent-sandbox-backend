package com.example.insurance.dto;

import com.example.insurance.model.Beneficiary;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BeneficiariesRequest(@NotEmpty @Size(max = 5) List<@Valid Beneficiary> beneficiaries) {
}
