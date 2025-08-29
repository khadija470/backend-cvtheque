package com.aconids.cvtheque.cv.mappers;

import com.aconids.cvtheque.cv.model.Formation;
import com.aconids.cvtheque.cv.resources.requests.RequestFormationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseFormationDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FormationMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Formation toEntity(RequestFormationDto dto);

    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    ResponseFormationDto toResponse(Formation entity);
}
