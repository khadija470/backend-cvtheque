package com.aconids.cvtheque.user.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.user.mappers.EtatCivilMapper;
import com.aconids.cvtheque.user.model.EtatCivil;
import com.aconids.cvtheque.user.repo.EtatCivilRepository;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import com.aconids.cvtheque.user.resources.requests.RequestEtatCivilDto;
import com.aconids.cvtheque.user.resources.responses.ResponseEtatCivilDto;
import com.aconids.cvtheque.user.services.interfaces.IEtatCivilService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EtatCivilServiceImpl implements IEtatCivilService {

    private final EtatCivilRepository repo;
    private final UtilisateurRepository utilisateurRepository;
    private final EtatCivilMapper mapper;

    @Override @Transactional
    public ResponseEtatCivilDto create(RequestEtatCivilDto dto) {
        if (repo.existsByCodeIgnoreCase(dto.code())) throw new DomainException("etatcivil.duplicate");
        EtatCivil e = mapper.toEntity(dto);
        return mapper.toResponse(repo.save(e));
    }

    @Override @Transactional
    public ResponseEtatCivilDto update(Long id, RequestEtatCivilDto dto) {
        var current = repo.findById(id).orElseThrow(() -> new DomainException("etatcivil.notFound"));
        if (!current.getCode().equalsIgnoreCase(dto.code()) && repo.existsByCodeIgnoreCase(dto.code()))
            throw new DomainException("etatcivil.duplicate");
        mapper.update(dto, current);
        return mapper.toResponse(repo.save(current));
    }

    @Override @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new DomainException("etatcivil.notFound");
        repo.deleteById(id);
    }

    @Override @Transactional(readOnly = true)
    public ResponseEtatCivilDto getById(Long id) {
        var e = repo.findById(id).orElseThrow(() -> new DomainException("etatcivil.notFound"));
        return mapper.toResponse(e);
    }

    @Override @Transactional(readOnly = true)
    public Page<ResponseEtatCivilDto> list(int page, int size) {
        var pageable = PageRequest.of(Math.max(0,page), Math.max(1,size), Sort.by("code").ascending());
        return repo.findAll(pageable).map(mapper::toResponse);
    }

}
