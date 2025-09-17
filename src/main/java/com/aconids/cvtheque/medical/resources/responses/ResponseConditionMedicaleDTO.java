package com.aconids.cvtheque.medical.resources.responses;

import com.aconids.cvtheque.medical.model.StatutCondition;
import java.time.LocalDate;

public record ResponseConditionMedicaleDTO(
        Long idCondition,
        String description,
        LocalDate dateDiagnostique,
        ResponseStatutConditionDto responseStatutConditionDto,
        LocalDate dateDerniereConsultation,
        ResponseDossierMedicalDTO responseDossierMedicalDTO
) {
}