package com.kisanvalue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FarmProfileRequest(
        @Positive double areaAcres,
        @NotBlank @Size(max = 40) String soilType,
        @NotBlank @Size(max = 120) String village,
        @NotBlank @Size(max = 120) String state) {
}
