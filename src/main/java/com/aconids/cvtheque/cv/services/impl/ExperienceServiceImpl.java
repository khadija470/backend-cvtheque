package com.aconids.cvtheque.cv.services.impl;

import com.aconids.cvtheque.common.CvValidators;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.ExperienceMapper;
import com.aconids.cvtheque.cv.model.Experience;
import com.aconids.cvtheque.cv.repo.ExperienceRepository;
import com.aconids.cvtheque.cv.resources.requests.RequestExperienceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseExperienceDto;
import com.aconids.cvtheque.cv.services.interfaces.IExperienceService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExperienceServiceImpl implements IExperienceService {

    private final ExperienceRepository experienceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ExperienceMapper mapper;

    @Override
    @Transactional
    public ResponseExperienceDto create(RequestExperienceDto dto) {
        Utilisateur user = utilisateurRepository.findById(dto.utilisateurId())
                .orElseThrow(() -> new DomainException("utilisateur.notFound"));

        CvValidators.checkDateRange(dto.dateDebut(), dto.dateFin(), "experience.date.range.invalid");

        boolean duplicate = experienceRepository
                .existsByUtilisateurIdAndEntrepriseIgnoreCaseAndPosteIgnoreCaseAndDateDebut(
                        dto.utilisateurId(), dto.entreprise(), dto.poste(), dto.dateDebut());
        if (duplicate) throw new DomainException("experience.duplicate");

        Experience entity = mapper.toEntity(dto);
        entity.setUtilisateur(user);

        entity = experienceRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseExperienceDto> listByUtilisateur(Long utilisateurId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by("dateDebut").descending());
        return experienceRepository.findByUtilisateurId(utilisateurId, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseExperienceDto getById(Long id) {
        Experience e = experienceRepository.findWithUtilisateurById(id)
                .orElseThrow(() -> new DomainException("experience.notFound"));
        return mapper.toResponse(e);
    }

    @Override
    @Transactional
    public ResponseExperienceDto update(Long experienceId, RequestExperienceDto dto) {
        Experience current = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new DomainException("experience.notFound"));

        boolean keysChanged =
                !Objects.equals(current.getEntreprise(), dto.entreprise()) ||
                        !Objects.equals(current.getPoste(), dto.poste()) ||
                        !Objects.equals(current.getDateDebut(), dto.dateDebut());

        CvValidators.checkDateRange(dto.dateDebut(), dto.dateFin(), "experience.date.range.invalid");

        if (keysChanged && experienceRepository
                .existsByUtilisateurIdAndEntrepriseIgnoreCaseAndPosteIgnoreCaseAndDateDebut(
                        current.getUtilisateur().getId(), dto.entreprise(), dto.poste(), dto.dateDebut())) {
            throw new DomainException("experience.duplicate");
        }

        current.setEntreprise(dto.entreprise());
        current.setPoste(dto.poste());
        current.setDateDebut(dto.dateDebut());
        current.setDateFin(dto.dateFin());
        current.setDescription(dto.description());

        return mapper.toResponse(experienceRepository.save(current));
    }

    @Override
    @Transactional
    public void delete(Long experienceId) {
        if (!experienceRepository.existsById(experienceId)) {
            throw new DomainException("experience.notFound");
        }
        experienceRepository.deleteById(experienceId);
    }
}