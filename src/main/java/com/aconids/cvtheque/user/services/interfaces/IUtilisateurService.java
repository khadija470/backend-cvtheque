package com.aconids.cvtheque.user.services.interfaces;

import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurUpdateDto;
import com.aconids.cvtheque.user.resources.requests.UserSearchRequest;
import org.springframework.data.domain.Page;

public interface IUtilisateurService {
    ResponseUtilisateurDto createUser(RequestUtilisateurDto dto);

    void activateOrdeactivate(String matricule,boolean enabled);

    public ResponseUtilisateurDto update(RequestUtilisateurUpdateDto dto);


    Page<ResponseUtilisateurDto> search(UserSearchRequest req);

}
