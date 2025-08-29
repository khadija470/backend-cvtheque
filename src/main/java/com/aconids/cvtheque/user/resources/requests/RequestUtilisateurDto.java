package com.aconids.cvtheque.user.resources.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RequestUtilisateurDto(
        @NotBlank String prenom,
        @NotBlank String nom,
        @NotBlank @Email String email,
        String telephone,
        String adresse,
        @NotBlank String matricule
) { }
