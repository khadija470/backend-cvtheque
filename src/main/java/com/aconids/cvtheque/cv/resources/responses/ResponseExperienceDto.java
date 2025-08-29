package com.aconids.cvtheque.cv.resources.responses;

import java.time.LocalDate;

public record ResponseExperienceDto(
        Long id,
        Long utilisateurId,
        String entreprise,
        String poste,
        LocalDate dateDebut,
        LocalDate dateFin,
        String description
) { }
