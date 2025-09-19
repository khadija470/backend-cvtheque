package com.aconids.cvtheque.user.resources.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record RequestUtilisateurDto(
        @NotBlank String matricule,
        @NotBlank String telephone,
        @NotBlank Long idService,
        Long idEtatCivil,
        @NotBlank String roleName,
        LocalDate dateNaissance,
        @NotBlank String prenom,
        @NotBlank String nom,
        @NotBlank @Email String email,
        String adresse,
        List<String> roles
) { }
