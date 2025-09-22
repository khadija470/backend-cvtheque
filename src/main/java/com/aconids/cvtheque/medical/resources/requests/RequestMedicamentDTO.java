package com.aconids.cvtheque.medical.resources.requests;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RequestMedicamentDTO(
        @NotBlank(message = "La description est obligatoire")
        String description,
        @NotBlank(message = "La posologie est obligatoire")
        String posologie,
        @NotNull(message = "Le dossier médical est obligatoire")
        RequestDossierMedicalDTO requestDossierMedicalDTO
) {
}