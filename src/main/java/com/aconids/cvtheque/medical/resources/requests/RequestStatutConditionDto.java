package com.aconids.cvtheque.medical.resources.requests;
import jakarta.validation.constraints.NotBlank;

public record RequestStatutConditionDto(
        @NotBlank String code,
        @NotBlank String description
) { }