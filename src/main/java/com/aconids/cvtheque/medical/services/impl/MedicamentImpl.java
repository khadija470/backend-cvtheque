package com.aconids.cvtheque.medical.services.impl;


import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.medical.resources.requests.RequestMedicamentDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseMedicamentDTO;
import com.aconids.cvtheque.medical.services.interfaces.IMedicamentService;
import com.aconids.cvtheque.medical.repo.DossierMedicalRepository;
import com.aconids.cvtheque.medical.mappers.DossierMedicalMapper;
import org.springframework.transaction.annotation.Transactional;
import com.aconids.cvtheque.medical.repo.MedicamentRepository;
import com.aconids.cvtheque.medical.model.Medicament;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MedicamentImpl implements IMedicamentService {

    private final MedicamentRepository medicamentRepository;
    private final DossierMedicalRepository dossierMedicalRepository;
    private final DossierMedicalMapper dossierMedicalMapper;

    public ResponseMedicamentDTO createMedicament(RequestMedicamentDTO createDTO) {
        log.info("Création d'un médicament pour le dossier {}", createDTO.requestDossierMedicalDTO());

        // Vérifier que le dossier médical existe
        if (!dossierMedicalRepository.existsDossierMedicalByTelephoneUrgence(createDTO.requestDossierMedicalDTO().telephoneUrgence())) throw new DomainException("medicament.dossier.notFound", createDTO.requestDossierMedicalDTO().telephoneUrgence());

        Medicament entity = dossierMedicalMapper.medicamentToEntity(createDTO);
        Medicament savedEntity = medicamentRepository.save(entity);

        log.info("Médicament créé avec l'ID: {}", savedEntity.getIdMedicament());
        log.info("medicament.created");

        return dossierMedicalMapper.medicamentToDTO(savedEntity);
    }

    @Transactional(readOnly = true)
    public ResponseMedicamentDTO getMedicamentById(Long id) {
        log.info("Récupération du médicament avec l'ID: {}", id);

        Medicament entity = medicamentRepository.findById(id)
                .orElseThrow(() -> new DomainException("medicament.notFound", id));

        return dossierMedicalMapper.medicamentToDTO(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseMedicamentDTO> getMedicamentsByDossier(Long idDossier) {
        log.info("Récupération des médicaments pour le dossier: {}", idDossier);

        // Vérifier que le dossier existe
        if (!dossierMedicalRepository.existsById(idDossier)) throw new DomainException("dossier.medical.notFound", idDossier);


        return medicamentRepository.findById(idDossier).stream()
                .map(dossierMedicalMapper::medicamentToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ResponseMedicamentDTO> searchMedicaments(Long idDossier, String keyword) {
        log.info("Recherche de médicaments pour le dossier {} avec le mot-clé: {}", idDossier, keyword);

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new DomainException("validation.field.required", "keyword");
        }

        // Vérifier que le dossier existe
        if (!dossierMedicalRepository.existsById(idDossier)) {
            throw new DomainException("dossier.medical.notFound", idDossier);
        }


        return medicamentRepository.findByIdDossierAndDescriptionContaining(idDossier, keyword).stream()
                .map(dossierMedicalMapper::medicamentToDTO)
                .collect(Collectors.toList());
    }

    public ResponseMedicamentDTO updateMedicament(Long id, RequestMedicamentDTO updateDTO) {
        log.info("Mise à jour du médicament avec l'ID: {}", id);

        Medicament entity = medicamentRepository.findById(id)
                .orElseThrow(() -> new DomainException("medicament.notFound" + id));

        dossierMedicalMapper.updateMedicamentEntity(entity, updateDTO);
        Medicament savedEntity = medicamentRepository.save(entity);

        log.info("Médicament mis à jour avec succès");
        return dossierMedicalMapper.medicamentToDTO(savedEntity);
    }

    public void deleteMedicament(Long id) {
        log.info("Suppression du médicament avec l'ID: {}", id);

        if (!medicamentRepository.existsById(id)) {
            throw new DomainException("medicament.notFound" + id);
        }

        medicamentRepository.deleteById(id);
        log.info("Médicament supprimé avec succès");
    }

    @Transactional(readOnly = true)
    public Long countMedicamentsByDossier(Long idDossier) {
        return medicamentRepository.countByIdDossier(idDossier);
    }
}
