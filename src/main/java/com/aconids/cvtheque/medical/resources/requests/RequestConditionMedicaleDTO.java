package com.aconids.cvtheque.medical.resources.requests;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;


public record RequestConditionMedicaleDTO(
        @NotBlank(message = "La description est obligatoire")
        String description,

        LocalDate dateDiagnostique,

        @NotNull(message = "Le statut est obligatoire")
        RequestStatutConditionDto statut,

        LocalDate dateDerniereConsultation,

        @NotNull(message = "Le dossier médical est obligatoire")
        RequestDossierMedicalDTO requestDossierMedicalDTO
) {
}