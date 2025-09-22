package com.aconids.cvtheque.medical.resources.responses;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;

import java.time.LocalDateTime;
import java.util.List;

public record ResponseDossierMedicalDTO(
        Long idDossier,
        ResponseUtilisateurDto responseUtilisateurDto,
        LocalDateTime dateCreation,
        String telephoneUrgence,
        String medecinTraitant,
        Integer nbrHopitaux,
        String niveauCouverture,
        List<ResponseConditionMedicaleDTO> conditionsMedicales,
        List<ResponseMedicamentDTO> medicaments
) {
}