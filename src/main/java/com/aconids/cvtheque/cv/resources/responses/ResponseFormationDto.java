package com.aconids.cvtheque.cv.resources.responses;

import java.time.LocalDate;

public record ResponseFormationDto(
        Long id,
        Long utilisateurId,
        String intitule,
        String ecole,
        String diplome,
        java.time.LocalDate dateDebut,
        java.time.LocalDate dateFin
) { }
