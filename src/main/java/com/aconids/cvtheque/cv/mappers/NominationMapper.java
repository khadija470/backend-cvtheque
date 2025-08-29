package com.aconids.cvtheque.cv.mappers;

import com.aconids.cvtheque.cv.model.Nomination;
import com.aconids.cvtheque.cv.resources.requests.RequestNominationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseNominationDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface NominationMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Nomination toEntity(RequestNominationDto dto);

    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    ResponseNominationDto toResponse(Nomination entity);
}
