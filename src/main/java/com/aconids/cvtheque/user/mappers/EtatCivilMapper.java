package com.aconids.cvtheque.user.mappers;
import com.aconids.cvtheque.user.model.EtatCivil;
import com.aconids.cvtheque.user.resources.requests.RequestEtatCivilDto;
import com.aconids.cvtheque.user.resources.responses.ResponseEtatCivilDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EtatCivilMapper {
    @Mapping(target = "id", ignore = true)
    EtatCivil toEntity(RequestEtatCivilDto dto);
    ResponseEtatCivilDto toResponse(EtatCivil entity);

    @Mapping(target = "id", ignore = true)
    void update(RequestEtatCivilDto dto, @MappingTarget EtatCivil entity);
}
