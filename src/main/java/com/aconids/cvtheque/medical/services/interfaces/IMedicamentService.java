package com.aconids.cvtheque.medical.services.interfaces;

import com.aconids.cvtheque.medical.resources.requests.RequestMedicamentDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseMedicamentDTO;
import java.util.List;

/**
 * Interface pour le service de gestion des médicaments
 */
public interface IMedicamentService {

    /**
     * Crée un nouveau médicament
     * @param createDTO Les données du médicament à créer
     * @return Le médicament créé
     */
    ResponseMedicamentDTO createMedicament(RequestMedicamentDTO createDTO);

    /**
     * Récupère un médicament par son ID
     * @param id L'ID du médicament
     * @return Le médicament
     */
    ResponseMedicamentDTO getMedicamentById(Long id);

    /**
     * Récupère tous les médicaments d'un dossier médical
     * @param idDossier L'ID du dossier médical
     * @return La liste des médicaments
     */
    List<ResponseMedicamentDTO> getMedicamentsByDossier(Long idDossier);

    /**
     * Recherche des médicaments par mot-clé dans la description
     * @param idDossier L'ID du dossier médical
     * @param keyword Le mot-clé de recherche
     * @return La liste des médicaments correspondants
     */
    List<ResponseMedicamentDTO> searchMedicaments(Long idDossier, String keyword);

    /**
     * Met à jour un médicament
     * @param id L'ID du médicament à mettre à jour
     * @param updateDTO Les nouvelles données
     * @return Le médicament mis à jour
     */
    ResponseMedicamentDTO updateMedicament(Long id, RequestMedicamentDTO updateDTO);

    /**
     * Supprime un médicament
     * @param id L'ID du médicament à supprimer
     */
    void deleteMedicament(Long id);

    /**
     * Compte le nombre de médicaments pour un dossier
     * @param idDossier L'ID du dossier médical
     * @return Le nombre de médicaments
     */
    Long countMedicamentsByDossier(Long idDossier);
}
