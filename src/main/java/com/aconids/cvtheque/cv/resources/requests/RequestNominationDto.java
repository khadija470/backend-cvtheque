package com.aconids.cvtheque.cv.resources.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RequestNominationDto(
        @NotNull Long utilisateurId,
        @NotBlank String titre,
        String description,
        @NotNull LocalDate dateNomination,
        Long idDocument
) { }
