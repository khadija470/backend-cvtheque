package com.aconids.cvtheque.user.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.cv.mappers.UtilisateurMapper;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UtilisateurServiceImpl implements IUtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurMapper mapper;

    @Override
    @Transactional
    public ResponseUtilisateurDto create(RequestUtilisateurDto dto) {
        if (utilisateurRepository.existsByEmail(dto.email())) {
            throw new DomainException("utilisateur.email.duplicate");
        }
        Utilisateur entity = mapper.toEntity(dto);
        entity = utilisateurRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseUtilisateurDto> listAll(int page, int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.max(1, size),
                Sort.by("nom").ascending().and(Sort.by("prenom").ascending()));
        return utilisateurRepository.findAll(pageable).map(mapper::toResponse);
    }
}
