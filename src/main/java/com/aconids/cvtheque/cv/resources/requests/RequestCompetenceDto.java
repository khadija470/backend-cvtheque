package com.aconids.cvtheque.cv.resources.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RequestCompetenceDto(
        @NotNull Long utilisateurId,
        @NotBlank String titre,
        String description
) { }
