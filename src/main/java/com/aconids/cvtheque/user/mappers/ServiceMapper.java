package com.aconids.cvtheque.user.mappers;

import com.aconids.cvtheque.user.model.Service;
import com.aconids.cvtheque.user.resources.requests.RequestServiceDto;
import com.aconids.cvtheque.user.resources.responses.ResponseServiceDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ServiceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "enfants", ignore = true)
    Service toEntity(RequestServiceDto dto);

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "childrenCount", expression = "java(e.getEnfants()==null?0:e.getEnfants().size())")
    ResponseServiceDto toResponse(Service e);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "enfants", ignore = true)
    void update(RequestServiceDto dto, @MappingTarget Service entity);
}