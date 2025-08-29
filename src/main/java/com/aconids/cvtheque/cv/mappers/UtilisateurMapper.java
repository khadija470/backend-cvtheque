package com.aconids.cvtheque.cv.mappers;

import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UtilisateurMapper {

    @Mapping(target = "id", ignore = true)
    Utilisateur toEntity(RequestUtilisateurDto dto);

    ResponseUtilisateurDto toResponse(Utilisateur entity);
}