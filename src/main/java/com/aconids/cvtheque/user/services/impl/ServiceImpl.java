package com.aconids.cvtheque.user.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.user.mappers.ServiceMapper;
import com.aconids.cvtheque.user.repo.ServiceRepository;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import com.aconids.cvtheque.user.resources.requests.RequestServiceDto;
import com.aconids.cvtheque.user.resources.responses.*;
import com.aconids.cvtheque.user.services.interfaces.IService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ServiceImpl implements IService {

    private final ServiceRepository repo;
    private final UtilisateurRepository utilisateurRepository;
    private final ServiceMapper mapper;

    @Override @Transactional
    public ResponseServiceDto create(RequestServiceDto dto) {
        if (repo.existsByCodeIgnoreCase(dto.code())) throw new DomainException("service.duplicate");

        com.aconids.cvtheque.user.model.Service entity = mapper.toEntity(dto);
        if (dto.parentId() != null) {
            com.aconids.cvtheque.user.model.Service parent = repo.findById(dto.parentId())
                    .orElseThrow(() -> new DomainException("service.parent.notFound"));
            entity.setParent(parent);
        }
        return mapper.toResponse(repo.save(entity));
    }

    @Override @Transactional
    public ResponseServiceDto update(Long id, RequestServiceDto dto) {
        com.aconids.cvtheque.user.model.Service current = repo.findById(id)
                .orElseThrow(() -> new DomainException("service.notFound"));

        if (!current.getCode().equalsIgnoreCase(dto.code())
                && repo.existsByCodeIgnoreCase(dto.code())) {
            throw new DomainException("service.duplicate");
        }

        mapper.update(dto, current);

        if (Objects.equals(id, dto.parentId()))
            throw new DomainException("service.parent.self");

        if (dto.parentId() != null) {
            com.aconids.cvtheque.user.model.Service parent = repo.findById(dto.parentId())
                    .orElseThrow(() -> new DomainException("service.parent.notFound"));
            current.setParent(parent);
        } else {
            current.setParent(null);
        }
        return mapper.toResponse(repo.save(current));
    }

    @Override @Transactional
    public void delete(Long id) {
        com.aconids.cvtheque.user.model.Service s = repo.findById(id).orElseThrow(() -> new DomainException("service.notFound"));
        if (s.getEnfants() != null && !s.getEnfants().isEmpty())
            throw new DomainException("service.hasChildren");
        repo.deleteById(id);
    }

    @Override @Transactional(readOnly = true)
    public ResponseServiceDto getById(Long id) {
        com.aconids.cvtheque.user.model.Service s = repo.findById(id).orElseThrow(() -> new DomainException("service.notFound"));
        return mapper.toResponse(s);
    }

    @Override @Transactional(readOnly = true)
    public Page<ResponseServiceDto> list(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0,page), Math.max(1,size),
                Sort.by("nom").ascending().and(Sort.by("code").ascending()));
        return repo.findAll(pageable).map(mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public List<ResponseServiceDto> listChildren(Long parentId) {
        return repo.findByParentId(parentId).stream().map(mapper::toResponse).toList();
    }

    @Override @Transactional(readOnly = true)
    public ResponseServiceNodeDto getTree(Long rootId) {
        com.aconids.cvtheque.user.model.Service root = repo.fetchWithChildren(rootId)
                .orElseThrow(() -> new DomainException("service.notFound"));
        return toNode(root);
    }

    private ResponseServiceNodeDto toNode(com.aconids.cvtheque.user.model.Service e) {
        List<ResponseServiceNodeDto> kids = e.getEnfants() == null ? List.of()
                : e.getEnfants().stream().map(this::toNode).toList();
        return new ResponseServiceNodeDto(e.getId(), e.getCode(), e.getNom(), e.getSigle(), e.getDirection(), kids);
    }
}