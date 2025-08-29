package com.aconids.cvtheque.cv.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.CompetenceMapper;
import com.aconids.cvtheque.cv.model.Competence;
import com.aconids.cvtheque.cv.repo.CompetenceRepository;
import com.aconids.cvtheque.cv.resources.requests.RequestCompetenceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseCompetenceDto;
import com.aconids.cvtheque.cv.services.interfaces.ICompetenceService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CompetenceServiceImpl implements ICompetenceService {

    private final CompetenceRepository competenceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CompetenceMapper mapper;

    @Override
    @Transactional
    public ResponseCompetenceDto create(RequestCompetenceDto dto) {
        Utilisateur user = utilisateurRepository.findById(dto.utilisateurId())
                .orElseThrow(() -> new DomainException("utilisateur.notFound"));

        boolean duplicate = competenceRepository
                .existsByUtilisateurIdAndTitreIgnoreCase(dto.utilisateurId(), dto.titre());
        if (duplicate) throw new DomainException("competence.duplicate");

        Competence entity = mapper.toEntity(dto);
        entity.setUtilisateur(user);

        return mapper.toResponse(competenceRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseCompetenceDto> listByUtilisateur(Long utilisateurId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("titre").ascending());
        return competenceRepository.findByUtilisateurId(utilisateurId, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseCompetenceDto getById(Long id) {
        var c = competenceRepository.findById(id).orElseThrow(() -> new DomainException("competence.notFound"));
        return mapper.toResponse(c);
    }

    @Override
    @Transactional
    public ResponseCompetenceDto update(Long competenceId, RequestCompetenceDto dto) {
        var current = competenceRepository.findById(competenceId)
                .orElseThrow(() -> new DomainException("competence.notFound"));

        boolean titleChanged = !Objects.equals(current.getTitre(), dto.titre());
        if (titleChanged && competenceRepository.existsByUtilisateurIdAndTitreIgnoreCase(
                current.getUtilisateur().getId(), dto.titre())) {
            throw new DomainException("competence.duplicate");
        }

        current.setTitre(dto.titre());
        current.setDescription(dto.description());
        return mapper.toResponse(competenceRepository.save(current));
    }

    @Override
    @Transactional
    public void delete(Long competenceId) {
        if (!competenceRepository.existsById(competenceId)) throw new DomainException("competence.notFound");
        competenceRepository.deleteById(competenceId);
    }
}