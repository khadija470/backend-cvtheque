package com.aconids.cvtheque.cv.resources.responses;

public record ResponseCompetenceDto(
        Long id,
        Long utilisateurId,
        String titre,
        String description
) { }
