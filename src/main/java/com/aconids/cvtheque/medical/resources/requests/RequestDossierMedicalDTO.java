package com.aconids.cvtheque.medical.resources.requests;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RequestDossierMedicalDTO(
        @NotNull(message = "L' utilisateur est obligatoire")
        RequestUtilisateurDto requestUtilisateurDto,

        @NotBlank(message = "Le téléphone d'urgence est obligatoire")
        String telephoneUrgence,

        String medecinTraitant,
        Integer nbrHopitaux,
        String niveauCouverture
) {
}