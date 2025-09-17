package com.aconids.cvtheque.medical.mappers;

import com.aconids.cvtheque.cv.mappers.UtilisateurMapper;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.medical.model.ConditionMedicale;
import com.aconids.cvtheque.medical.model.DossierMedical;
import com.aconids.cvtheque.medical.model.Medicament;
import com.aconids.cvtheque.medical.resources.requests.RequestConditionMedicaleDTO;
import com.aconids.cvtheque.medical.resources.requests.RequestDossierMedicalDTO;
import com.aconids.cvtheque.medical.resources.requests.RequestMedicamentDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseConditionMedicaleDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseDossierMedicalDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseMedicamentDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseStatutConditionDto;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper pour la conversion entre les entités du domaine médical et leurs DTOs correspondants.
 * Cette classe utilise les records Java pour les DTOs et assure une conversion bidirectionnelle.
 */
@Component
public class DossierMedicalMapper {


    private final UtilisateurMapper utilisateurMapper;
    private final StatutConditionMapper statutConditionMapper;

    public DossierMedicalMapper(UtilisateurMapper utilisateurMapper, StatutConditionMapper statutConditionMapper) {
        this.utilisateurMapper = utilisateurMapper;
        this.statutConditionMapper = statutConditionMapper;
    }

    /**
     * Convertit une entité DossierMedical en DTO
     */
    public ResponseDossierMedicalDTO toDTO(DossierMedical entity) {
        if (entity == null) return null;

        List<ResponseConditionMedicaleDTO> conditionsMedicales = entity.getConditionsMedicales() != null
                ? entity.getConditionsMedicales().stream()
                .map(this::conditionToDTO)
                .collect(Collectors.toList())
                : Collections.emptyList();

        List<ResponseMedicamentDTO> medicaments = entity.getMedicaments() != null
                ? entity.getMedicaments().stream()
                .map(this::medicamentToDTO)
                .collect(Collectors.toList())
                : Collections.emptyList();

        return new ResponseDossierMedicalDTO(
                entity.getIdDossier(),
                utilisateurMapper.toResponse(entity.getUtilisateur()),
                entity.getDateCreation(),
                entity.getTelephoneUrgence(),
                entity.getMedecinTraitant(),
                entity.getNbrHopitaux(),
                entity.getNiveauCouverture(),
                conditionsMedicales,
                medicaments
        );
    }

    /**
     * Convertit un DTO de création en entité DossierMedical
     */
    public DossierMedical toEntity(RequestDossierMedicalDTO dto) {
        if (dto == null) return null;

        DossierMedical entity = new DossierMedical();
        entity.setUtilisateur(utilisateurMapper.toEntity(dto.requestUtilisateurDto()));
        entity.setTelephoneUrgence(dto.telephoneUrgence());
        entity.setMedecinTraitant(dto.medecinTraitant());
        entity.setNbrHopitaux(dto.nbrHopitaux());
        entity.setNiveauCouverture(dto.niveauCouverture());

        return entity;
    }

    /**
     * Met à jour une entité DossierMedical existante avec les données du DTO
     */
    public void updateEntity(DossierMedical entity, RequestDossierMedicalDTO dto) {
        if (entity == null || dto == null) return;

        entity.setTelephoneUrgence(dto.telephoneUrgence());
        entity.setMedecinTraitant(dto.medecinTraitant());
        entity.setNbrHopitaux(dto.nbrHopitaux());
        entity.setNiveauCouverture(dto.niveauCouverture());
    }


    /**
     * Convertit une entité ConditionMedicale en DTO
     */
    public ResponseConditionMedicaleDTO conditionToDTO(ConditionMedicale entity) {
        if (entity == null) return null;

        ResponseStatutConditionDto responseStatutConditionDto = statutConditionMapper.toResponse(entity.getStatutCondition());

        ResponseDossierMedicalDTO responseDossierMedicalDTO = toDTO(entity.getDossierMedical());
        

        return new ResponseConditionMedicaleDTO(
                entity.getIdCondition(),
                entity.getDescription(),
                entity.getDateDiagnostique(),
                responseStatutConditionDto,
                entity.getDateDerniereConsultation(),
                responseDossierMedicalDTO
        );
    }

    /**
     * Convertit un DTO de création en entité ConditionMedicale
     */
    public ConditionMedicale conditionToEntity(RequestConditionMedicaleDTO dto) {
        if (dto == null) return null;

        ConditionMedicale entity = new ConditionMedicale();
        entity.setDescription(dto.description());
        entity.setDateDiagnostique(dto.dateDiagnostique());
        entity.setStatutCondition(statutConditionMapper.toEntity(dto.statut()));
        entity.setDateDerniereConsultation(dto.dateDerniereConsultation());
        entity.setDossierMedical(toEntity(dto.requestDossierMedicalDTO()));

        return entity;
    }

    /**
     * Met à jour une entité ConditionMedicale existante avec les données du DTO
     */
    public void updateConditionEntity(ConditionMedicale entity, RequestConditionMedicaleDTO dto) {
        if (entity == null || dto == null) return;

        entity.setDescription(dto.description());
        entity.setDateDiagnostique(dto.dateDiagnostique());
        entity.setStatutCondition(statutConditionMapper.toEntity(dto.statut()));
        entity.setDateDerniereConsultation(dto.dateDerniereConsultation());
    }

    /**
     * Convertit une liste d'entités ConditionMedicale en liste de DTOs
     */
    public List<ResponseConditionMedicaleDTO> conditionsToDTO(List<ConditionMedicale> entities) {
        if (entities == null) return Collections.emptyList();

        return entities.stream()
                .map(this::conditionToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une entité Medicament en DTO
     */
    public ResponseMedicamentDTO medicamentToDTO(Medicament entity) {
        if (entity == null) return null;

        ResponseDossierMedicalDTO responseDossierMedicalDTO = toDTO(entity.getDossierMedical());

        return new ResponseMedicamentDTO(
                entity.getIdMedicament(),
                entity.getDescription(),
                entity.getPosologie(),
                responseDossierMedicalDTO
        );
    }

    /**
     * Convertit un DTO de création en entité Medicament
     */
    public Medicament medicamentToEntity(RequestMedicamentDTO dto) {
        if (dto == null) return null;

        DossierMedical dossierMedical = toEntity(dto.requestDossierMedicalDTO());

        Medicament entity = new Medicament();
        entity.setDescription(dto.description());
        entity.setPosologie(dto.posologie());
        entity.setDossierMedical(dossierMedical);

        return entity;
    }

    /**
     * Met à jour une entité Medicament existante avec les données du DTO
     */
    public void updateMedicamentEntity(Medicament entity, RequestMedicamentDTO dto) {
        if (entity == null || dto == null) return;

        entity.setDescription(dto.description());
        entity.setPosologie(dto.posologie());
    }

    /**
     * Convertit une liste d'entités Medicament en liste de DTOs
     */
    public List<ResponseMedicamentDTO> medicamentsToDTO(List<Medicament> entities) {
        if (entities == null) return Collections.emptyList();

        return entities.stream()
                .map(this::medicamentToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste d'entités DossierMedical en liste de DTOs
     */
    public List<ResponseDossierMedicalDTO> dossiersToDTO(List<DossierMedical> entities) {
        if (entities == null) return Collections.emptyList();

        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Crée un DTO de dossier médical sans les détails (conditions et médicaments)
     * Utile pour les listes ou aperçus
     */
    public ResponseDossierMedicalDTO toDTOWithoutDetails(DossierMedical entity) {
        if (entity == null) return null;

        ResponseUtilisateurDto responseUtilisateurDto = utilisateurMapper.toResponse(entity.getUtilisateur());

        return new ResponseDossierMedicalDTO(
                entity.getIdDossier(),
                responseUtilisateurDto,
                entity.getDateCreation(),
                entity.getTelephoneUrgence(),
                entity.getMedecinTraitant(),
                entity.getNbrHopitaux(),
                entity.getNiveauCouverture(),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }
}