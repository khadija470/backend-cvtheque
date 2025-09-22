package com.aconids.cvtheque.cv.resources.responses;

public record ResponseUtilisateurDto(
        Long id,
        String prenom,
        String nom,
        String email,
        String telephone,
        String matricule,
        boolean active,
        Long serviceId,
        String serviceName
) { }
