package com.aconids.cvtheque.cv.services.impl;

import com.aconids.cvtheque.common.CvValidators;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.FormationMapper;
import com.aconids.cvtheque.cv.model.Formation;
import com.aconids.cvtheque.cv.repo.FormationRepository;
import com.aconids.cvtheque.cv.resources.requests.RequestFormationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseFormationDto;
import com.aconids.cvtheque.cv.services.interfaces.IFormationService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FormationServiceImpl implements IFormationService {

    private final FormationRepository formationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final FormationMapper mapper;

    @Override
    @Transactional
    public ResponseFormationDto create(RequestFormationDto dto) {
        Utilisateur user = utilisateurRepository.findById(dto.utilisateurId())
                .orElseThrow(() -> new DomainException("utilisateur.notFound"));

        CvValidators.checkDateRange(dto.dateDebut(), dto.dateFin(), "formation.date.range.invalid");

        boolean duplicate = formationRepository
                .existsByUtilisateurIdAndIntituleIgnoreCaseAndEcoleIgnoreCase(
                        dto.utilisateurId(), dto.intitule(), dto.ecole());
        if (duplicate) throw new DomainException("formation.duplicate");

        Formation entity = mapper.toEntity(dto);
        entity.setUtilisateur(user);

        return mapper.toResponse(formationRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseFormationDto> listByUtilisateur(Long utilisateurId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("dateDebut").descending());
        return formationRepository.findByUtilisateurId(utilisateurId, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseFormationDto getById(Long id) {
        var f = formationRepository.findById(id).orElseThrow(() -> new DomainException("formation.notFound"));
        return mapper.toResponse(f);
    }

    @Override
    @Transactional
    public ResponseFormationDto update(Long formationId, RequestFormationDto dto) {
        var current = formationRepository.findById(formationId)
                .orElseThrow(() -> new DomainException("formation.notFound"));

        CvValidators.checkDateRange(dto.dateDebut(), dto.dateFin(), "formation.date.range.invalid");

        boolean keysChanged =
                !Objects.equals(current.getIntitule(), dto.intitule()) ||
                        !Objects.equals(current.getEcole(), dto.ecole());
        if (keysChanged && formationRepository.existsByUtilisateurIdAndIntituleIgnoreCaseAndEcoleIgnoreCase(
                current.getUtilisateur().getId(), dto.intitule(), dto.ecole())) {
            throw new DomainException("formation.duplicate");
        }

        current.setIntitule(dto.intitule());
        current.setEcole(dto.ecole());
        current.setDiplome(dto.diplome());
        current.setDateDebut(dto.dateDebut());
        current.setDateFin(dto.dateFin());

        return mapper.toResponse(formationRepository.save(current));
    }

    @Override
    @Transactional
    public void delete(Long formationId) {
        if (!formationRepository.existsById(formationId)) throw new DomainException("formation.notFound");
        formationRepository.deleteById(formationId);
    }
}