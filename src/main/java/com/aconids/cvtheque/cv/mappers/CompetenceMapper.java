package com.aconids.cvtheque.cv.mappers;

import com.aconids.cvtheque.cv.model.Competence;
import com.aconids.cvtheque.cv.resources.requests.RequestCompetenceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseCompetenceDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CompetenceMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Competence toEntity(RequestCompetenceDto dto);

    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    ResponseCompetenceDto toResponse(Competence entity);
}
