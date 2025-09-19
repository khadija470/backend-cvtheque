package com.aconids.cvtheque.cv.resources.responses;

public record ResponseUtilisateurDto(
        Long id,
        String prenom,
        String nom,
        String email,
        String telephone,
//        String adresse,
        String matricule
        //String roleName
) { }
