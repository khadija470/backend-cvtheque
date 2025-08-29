package com.aconids.cvtheque.cv.resources.requests;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RequestExperienceDto(
        @NotNull Long utilisateurId,
        @NotBlank String entreprise,
        @NotBlank String poste,
        @NotNull LocalDate dateDebut,
        LocalDate dateFin,           // null = poste actuel
        @Size(max = 10000) String description
) { }
