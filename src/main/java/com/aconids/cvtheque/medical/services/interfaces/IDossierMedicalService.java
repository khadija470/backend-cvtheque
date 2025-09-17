package com.aconids.cvtheque.medical.services.interfaces;
import com.aconids.cvtheque.medical.resources.requests.RequestDossierMedicalDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseDossierMedicalDTO;
import java.util.List;


/**
 * Interface pour le service de gestion des dossiers médicaux
 */
public interface IDossierMedicalService {
    /**
     * Crée un nouveau dossier médical
     * @param createDTO Les données du dossier à créer
     * @return Le dossier médical créé
     */
    ResponseDossierMedicalDTO createDossier(RequestDossierMedicalDTO createDTO);

    /**
     * Récupère un dossier médical par son ID
     * @param id L'ID du dossier
     * @return Le dossier médical
     */
    ResponseDossierMedicalDTO getDossierById(Long id);

    /**
     * Récupère le dossier médical d'un utilisateur
     * @param userId L'ID de l'utilisateur
     * @return Le dossier médical de l'utilisateur
     */
    ResponseDossierMedicalDTO getDossierByUserId(Long userId);

    /**
     * Récupère tous les dossiers médicaux
     * @return La liste de tous les dossiers médicaux
     */
    List<ResponseDossierMedicalDTO> getAllDossiers();

    /**
     * Met à jour un dossier médical
     * @param id L'ID du dossier à mettre à jour
     * @param updateDTO Les nouvelles données
     * @return Le dossier médical mis à jour
     */
    ResponseDossierMedicalDTO updateDossier(Long id, RequestDossierMedicalDTO updateDTO);

    /**
     * Supprime un dossier médical
     * @param id L'ID du dossier à supprimer
     */
    void deleteDossier(Long id);

    /**
     * Vérifie si un utilisateur possède déjà un dossier médical
     * @param userId L'ID de l'utilisateur
     * @return true si l'utilisateur possède un dossier médical, false sinon
     */
    boolean dossierExistsForUser(Long userId);

}