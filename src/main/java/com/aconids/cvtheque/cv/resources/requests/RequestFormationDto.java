package com.aconids.cvtheque.cv.resources.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RequestFormationDto(
        @NotNull Long utilisateurId,
        @NotBlank String intitule,
        @NotBlank String ecole,
        String diplome,
        @NotNull LocalDate dateDebut,
        LocalDate dateFin
) { }
