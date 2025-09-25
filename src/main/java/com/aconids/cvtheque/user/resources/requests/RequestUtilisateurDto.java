package com.aconids.cvtheque.user.resources.requests;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record RequestUtilisateurDto(
        @NotBlank String matricule,
        @NotBlank String telephone,
        @NotNull Long idService,
        @NotNull Long idEtatCivil,
        LocalDate dateNaissance,
        @NotBlank String prenom,
        @NotBlank String nom,
        @NotBlank @Email String email,
        String adresse,
        @NotEmpty List<@NotBlank String> roles
) { }
