package com.aconids.cvtheque.medical.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.medical.model.DossierMedical;
import com.aconids.cvtheque.medical.resources.responses.ResponseDossierMedicalDTO;
import com.aconids.cvtheque.medical.resources.requests.RequestDossierMedicalDTO;
import com.aconids.cvtheque.medical.services.interfaces.IDossierMedicalService;
import com.aconids.cvtheque.medical.repo.DossierMedicalRepository;
import com.aconids.cvtheque.medical.mappers.DossierMedicalMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class DossierMedicalImpl implements IDossierMedicalService {

    private final DossierMedicalRepository dossierMedicalRepository;
    private final DossierMedicalMapper dossierMedicalMapper;


    public ResponseDossierMedicalDTO createDossier(RequestDossierMedicalDTO createDTO) {
        log.info("Création d'un dossier médical pour l'utilisateur {}", createDTO.requestUtilisateurDto());

        // Vérifier si l'utilisateur a déjà un dossier médical
        if (dossierMedicalRepository.existsDossierMedicalByTelephoneUrgence(createDTO.telephoneUrgence())) throw new DomainException("L'utilisateur possède déjà un dossier médical");


        DossierMedical entity = dossierMedicalMapper.toEntity(createDTO);
        DossierMedical savedEntity = dossierMedicalRepository.save(entity);

        log.info("Dossier médical créé avec l'ID: {}", savedEntity.getIdDossier());
        return dossierMedicalMapper.toDTO(savedEntity);
    }

    @Transactional(readOnly = true)
    public ResponseDossierMedicalDTO getDossierById(Long id) {
        log.info("Récupération du dossier médical avec l'ID: {}", id);

        DossierMedical entity = dossierMedicalRepository.findByIdWithDetails(id).orElseThrow(() -> new DomainException("Dossier médical non trouvé avec l'ID: " + id));

        return dossierMedicalMapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public ResponseDossierMedicalDTO getDossierByUserId(Long userId) {
        log.info("Récupération du dossier médical pour l'utilisateur: {}", userId);

        DossierMedical entity = dossierMedicalRepository.findByIdUserWithDetails(userId)
                .orElseThrow(() -> new DomainException("Aucun dossier médical trouvé pour l'utilisateur: " + userId));

        return dossierMedicalMapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseDossierMedicalDTO> getAllDossiers() {
        log.info("Récupération de tous les dossiers médicaux");

        return dossierMedicalRepository.findAll().stream()
                .map(dossierMedicalMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ResponseDossierMedicalDTO updateDossier(Long id, RequestDossierMedicalDTO updateDTO) {
        log.info("Mise à jour du dossier médical avec l'ID: {}", id);

        DossierMedical entity = dossierMedicalRepository.findById(id)
                .orElseThrow(() -> new DomainException("Dossier médical non trouvé avec l'ID: " + id));

        dossierMedicalMapper.updateEntity(entity, updateDTO);
        DossierMedical savedEntity = dossierMedicalRepository.save(entity);

        log.info("Dossier médical mis à jour avec succès");
        return dossierMedicalMapper.toDTO(savedEntity);
    }

    public void deleteDossier(Long id) {
        log.info("Suppression du dossier médical avec l'ID: {}", id);

        if (!dossierMedicalRepository.existsById(id)) throw new DomainException("Dossier médical non trouvé avec l'ID: " + id);

        dossierMedicalRepository.deleteById(id);
        log.info("Dossier médical supprimé avec succès");
    }

    @Transactional(readOnly = true)
    public boolean dossierExistsForUser(Long userId) {
        return dossierMedicalRepository.existsById(userId);
    }
}
