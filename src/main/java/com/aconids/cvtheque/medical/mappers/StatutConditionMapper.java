package com.aconids.cvtheque.medical.mappers;

import com.aconids.cvtheque.medical.model.StatutCondition;
import com.aconids.cvtheque.medical.resources.requests.RequestStatutConditionDto;
import com.aconids.cvtheque.medical.resources.responses.ResponseStatutConditionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StatutConditionMapper {
    @Mapping(target = "id", ignore = true)
    StatutCondition toEntity(RequestStatutConditionDto dto);
    ResponseStatutConditionDto toResponse(StatutCondition entity);

    @Mapping(target = "id", ignore = true)
    void update(RequestStatutConditionDto dto, @MappingTarget StatutCondition entity);
}
