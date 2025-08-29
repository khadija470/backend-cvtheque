package com.aconids.cvtheque.cv.mappers;

import com.aconids.cvtheque.cv.model.Experience;
import com.aconids.cvtheque.cv.resources.requests.RequestExperienceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseExperienceDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ExperienceMapper {

    /** DTO -> Entity*/
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Experience toEntity(RequestExperienceDto dto);

    /** Entity -> DTO */
    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    ResponseExperienceDto toResponse(Experience entity);
}
