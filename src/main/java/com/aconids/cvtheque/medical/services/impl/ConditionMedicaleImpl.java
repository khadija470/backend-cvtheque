package com.aconids.cvtheque.medical.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.medical.mappers.DossierMedicalMapper;
import com.aconids.cvtheque.medical.model.ConditionMedicale;
import com.aconids.cvtheque.medical.model.StatutCondition;
import com.aconids.cvtheque.medical.repo.ConditionMedicaleRepository;
import com.aconids.cvtheque.medical.repo.DossierMedicalRepository;
import com.aconids.cvtheque.medical.resources.requests.RequestConditionMedicaleDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseConditionMedicaleDTO;
import com.aconids.cvtheque.medical.services.interfaces.IConditionMedicaleService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ConditionMedicaleImpl implements IConditionMedicaleService {

    private final ConditionMedicaleRepository conditionMedicaleRepository;
    private final DossierMedicalRepository dossierMedicalRepository;
    private final DossierMedicalMapper mapper;

    @Override
    public ResponseConditionMedicaleDTO createCondition(RequestConditionMedicaleDTO createDTO) {
        log.info("Création d'une condition médicale pour le dossier {}", createDTO.requestDossierMedicalDTO());

        // Vérifier que le dossier médical existe
        if (!dossierMedicalRepository.existsDossierMedicalByTelephoneUrgence(createDTO.requestDossierMedicalDTO().telephoneUrgence())) throw new DomainException("statut_condition.duplicate");

        ConditionMedicale entity = mapper.conditionToEntity(createDTO);
        ConditionMedicale savedEntity = conditionMedicaleRepository.save(entity);

        log.info("Condition médicale créée avec l'ID: {}", savedEntity.getIdCondition());
        return mapper.conditionToDTO(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseConditionMedicaleDTO getConditionById(Long id) {
        log.info("Récupération de la condition médicale avec l'ID: {}", id);

        ConditionMedicale entity = conditionMedicaleRepository.findById(id)
                .orElseThrow(() -> new DomainException("Condition médicale non trouvée avec l'ID: " + id));

        return mapper.conditionToDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponseConditionMedicaleDTO> getConditionsByDossier(Long idDossier) {
        log.info("Récupération des conditions médicales pour le dossier: {}", idDossier);

        return conditionMedicaleRepository.findConditionsMedicaleByIdDossier(idDossier).stream()
                .map(mapper::conditionToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponseConditionMedicaleDTO> getConditionsByDossierAndStatut(Long idDossier, Long idStatut) {
        log.info("Récupération des conditions médicales pour le dossier {} avec le statut {}", idDossier, idStatut);

        return conditionMedicaleRepository.findByIdDossierAndStatut(idDossier, idStatut).stream()
                .map(mapper::conditionToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponseConditionMedicaleDTO> getConditionsNeedingFollowUp(Long idDossier, int monthsAgo) {
        LocalDate cutoffDate = LocalDate.now().minusMonths(monthsAgo);

        return conditionMedicaleRepository.findConditionsNeedingFollowUp(idDossier, cutoffDate).stream()
                .map(mapper::conditionToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ResponseConditionMedicaleDTO updateCondition(Long id, RequestConditionMedicaleDTO updateDTO) {
        log.info("Mise à jour de la condition médicale avec l'ID: {}", id);

        ConditionMedicale entity = conditionMedicaleRepository.findById(id)
                .orElseThrow(() -> new DomainException("Condition médicale non trouvée avec l'ID: " + id));

        mapper.updateConditionEntity(entity, updateDTO);
        ConditionMedicale savedEntity = conditionMedicaleRepository.save(entity);

        log.info("Condition médicale mise à jour avec succès");
        return mapper.conditionToDTO(savedEntity);
    }

    @Override
    public void deleteCondition(Long id) {
        log.info("Suppression de la condition médicale avec l'ID: {}", id);

        if (!conditionMedicaleRepository.existsById(id)) {
            throw new DomainException("Condition médicale non trouvée avec l'ID: " + id);
        }

        conditionMedicaleRepository.deleteById(id);
        log.info("Condition médicale supprimée avec succès");
    }

    @Override
    public ResponseConditionMedicaleDTO updateConditionStatus(Long id, StatutCondition nouveauStatut) {
        log.info("Mise à jour du statut de la condition médicale {} vers {}", id, nouveauStatut);

        ConditionMedicale entity = conditionMedicaleRepository.findById(id)
                .orElseThrow(() -> new DomainException("Condition médicale non trouvée avec l'ID: " + id));

        entity.setStatutCondition(nouveauStatut);
        ConditionMedicale savedEntity = conditionMedicaleRepository.save(entity);

        log.info("Statut de la condition médicale mis à jour avec succès");
        return mapper.conditionToDTO(savedEntity);
    }

}
