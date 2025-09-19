package com.aconids.cvtheque.user.resources.requests;

import java.time.LocalDate;
public record RequestUtilisateurUpdateDto(
        String prenom,
        String nom,
        String email,
        String telephone,
        Long idService,
        Long idEtatCivil,
        Long id,
        LocalDate dateNaissance,
        String roleName
) {}
