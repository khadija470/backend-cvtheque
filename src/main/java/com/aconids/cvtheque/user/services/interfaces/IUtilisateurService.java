package com.aconids.cvtheque.user.services.interfaces;

import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import org.springframework.data.domain.Page;

public interface IUtilisateurService {
    ResponseUtilisateurDto create(RequestUtilisateurDto dto);
    Page<ResponseUtilisateurDto> listAll(int page, int size);
}
