package com.aconids.cvtheque.medical.services.interfaces;
import com.aconids.cvtheque.medical.model.StatutCondition;
import com.aconids.cvtheque.medical.resources.requests.RequestConditionMedicaleDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseConditionMedicaleDTO;
import java.util.List;

/**
 * Interface pour le service de gestion des conditions médicales
 */
public interface IConditionMedicaleService {

    /**
     * Crée une nouvelle condition médicale
     * @param createDTO Les données de la condition à créer
     * @return La condition médicale créée
     */
    ResponseConditionMedicaleDTO createCondition(RequestConditionMedicaleDTO createDTO);

    /**
     * Récupère une condition médicale par son ID
     * @param id L'ID de la condition
     * @return La condition médicale
     */
    ResponseConditionMedicaleDTO getConditionById(Long id);

    /**
     * Récupère toutes les conditions médicales d'un dossier
     * @param idDossier L'ID du dossier médical
     * @return La liste des conditions médicales
     */
    List<ResponseConditionMedicaleDTO> getConditionsByDossier(Long idDossier);

    /**
     * Récupère les conditions médicales par dossier et statut
     * @param idDossier L'ID du dossier médical
     * @param statut Le statut recherché
     * @return La liste des conditions médicales avec le statut spécifié
     */
    List<ResponseConditionMedicaleDTO> getConditionsByDossierAndStatut(Long idDossier, Long idStatut);

    /**
     * Récupère les conditions nécessitant un suivi médical
     * @param idDossier L'ID du dossier médical
     * @param monthsAgo Nombre de mois depuis la dernière consultation
     * @return La liste des conditions nécessitant un suivi
     */
    List<ResponseConditionMedicaleDTO> getConditionsNeedingFollowUp(Long idDossier, int monthsAgo);

    /**
     * Met à jour une condition médicale
     * @param id L'ID de la condition à mettre à jour
     * @param updateDTO Les nouvelles données
     * @return La condition médicale mise à jour
     */
    ResponseConditionMedicaleDTO updateCondition(Long id, RequestConditionMedicaleDTO updateDTO);

    /**
     * Supprime une condition médicale
     * @param id L'ID de la condition à supprimer
     */
    void deleteCondition(Long id);

    /**
     * Met à jour le statut d'une condition médicale
     * @param id L'ID de la condition
     * @param nouveauStatut Le nouveau statut
     * @return La condition médicale mise à jour
     */
    ResponseConditionMedicaleDTO updateConditionStatus(Long id, StatutCondition nouveauStatut);
}