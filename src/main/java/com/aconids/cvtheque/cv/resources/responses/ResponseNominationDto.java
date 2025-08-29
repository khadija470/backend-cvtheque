package com.aconids.cvtheque.cv.resources.responses;

import java.time.LocalDate;

public record ResponseNominationDto(
        Long id,
        Long utilisateurId,
        String titre,
        String description,
        LocalDate dateNomination,
        Long idDocument
) { }
