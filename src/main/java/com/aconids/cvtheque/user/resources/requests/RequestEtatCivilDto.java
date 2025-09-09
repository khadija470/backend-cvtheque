package com.aconids.cvtheque.user.resources.requests;
import jakarta.validation.constraints.NotBlank;

public record RequestEtatCivilDto(
        @NotBlank String code,
        @NotBlank String description
) { }