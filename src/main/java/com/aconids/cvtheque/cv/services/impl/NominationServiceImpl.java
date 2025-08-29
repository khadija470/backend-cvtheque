package com.aconids.cvtheque.cv.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.NominationMapper;
import com.aconids.cvtheque.cv.model.Nomination;
import com.aconids.cvtheque.cv.repo.NominationRepository;
import com.aconids.cvtheque.cv.resources.requests.RequestNominationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseNominationDto;
import com.aconids.cvtheque.cv.services.interfaces.INominationService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NominationServiceImpl implements INominationService {

    private final NominationRepository nominationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NominationMapper mapper;

    @Override
    @Transactional
    public ResponseNominationDto create(RequestNominationDto dto) {
        Utilisateur user = utilisateurRepository.findById(dto.utilisateurId())
                .orElseThrow(() -> new DomainException("utilisateur.notFound"));

        Nomination entity = mapper.toEntity(dto);
        entity.setUtilisateur(user);

        return mapper.toResponse(nominationRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseNominationDto> listByUtilisateur(Long utilisateurId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("dateNomination").descending());
        return nominationRepository.findByUtilisateurId(utilisateurId, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponseNominationDto> listByUtilisateurAndPeriode(Long utilisateurId, LocalDate start, LocalDate end) {
        return nominationRepository.findByUtilisateurIdAndDateNominationBetween(utilisateurId, start, end)
                .stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseNominationDto getById(Long id) {
        var n = nominationRepository.findById(id).orElseThrow(() -> new DomainException("nomination.notFound"));
        return mapper.toResponse(n);
    }

    @Override
    @Transactional
    public ResponseNominationDto update(Long nominationId, RequestNominationDto dto) {
        var current = nominationRepository.findById(nominationId)
                .orElseThrow(() -> new DomainException("nomination.notFound"));

        current.setTitre(dto.titre());
        current.setDescription(dto.description());
        current.setDateNomination(dto.dateNomination());
        current.setIdDocument(dto.idDocument());

        return mapper.toResponse(nominationRepository.save(current));
    }

    @Override
    @Transactional
    public void delete(Long nominationId) {
        if (!nominationRepository.existsById(nominationId)) throw new DomainException("nomination.notFound");
        nominationRepository.deleteById(nominationId);
    }
}