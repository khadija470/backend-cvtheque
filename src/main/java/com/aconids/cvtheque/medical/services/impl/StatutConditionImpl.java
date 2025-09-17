package com.aconids.cvtheque.medical.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.medical.mappers.StatutConditionMapper;
import com.aconids.cvtheque.medical.model.StatutCondition;
import com.aconids.cvtheque.medical.repo.StatutConditionRepository;
import com.aconids.cvtheque.medical.resources.requests.RequestStatutConditionDto;
import com.aconids.cvtheque.medical.resources.responses.ResponseStatutConditionDto;
import com.aconids.cvtheque.medical.services.interfaces.IStatutConditionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StatutConditionImpl implements IStatutConditionService {

    private final StatutConditionRepository repo;
    private final StatutConditionMapper mapper;

    @Override @Transactional
    public ResponseStatutConditionDto create(RequestStatutConditionDto dto) {
        if (repo.existsByCodeIgnoreCase(dto.code())) throw new DomainException("statut_condition.duplicate");
        StatutCondition e = mapper.toEntity(dto);
        return mapper.toResponse(repo.save(e));
    }

    @Override @Transactional
    public ResponseStatutConditionDto update(Long id, RequestStatutConditionDto dto) {
        var current = repo.findById(id).orElseThrow(() -> new DomainException("statut_condition.notFound"));
        if (!current.getCode().equalsIgnoreCase(dto.code()) && repo.existsByCodeIgnoreCase(dto.code()))
            throw new DomainException("statut_condition.duplicate");
        mapper.update(dto, current);
        return mapper.toResponse(repo.save(current));
    }

    @Override @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new DomainException("statut_condition.notFound");
        repo.deleteById(id);
    }

    @Override @Transactional(readOnly = true)
    public ResponseStatutConditionDto getById(Long id) {
        var e = repo.findById(id).orElseThrow(() -> new DomainException("statut_condition.notFound"));
        return mapper.toResponse(e);
    }

    @Override @Transactional(readOnly = true)
    public Page<ResponseStatutConditionDto> list(int page, int size) {
        var pageable = PageRequest.of(Math.max(0,page), Math.max(1,size), Sort.by("code").ascending());
        return repo.findAll(pageable).map(mapper::toResponse);
    }

}
