package com.aconids.cvtheque.medical.resources.responses;
public record ResponseMedicamentDTO(
        Long idMedicament,
        String description,
        String posologie,
        ResponseDossierMedicalDTO responseDossierMedicalDTO
) {
}