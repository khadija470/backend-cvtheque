package com.aconids.cvtheque.cv.services.interfaces;

import com.aconids.cvtheque.cv.resources.requests.RequestFormationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseFormationDto;
import org.springframework.data.domain.Page;

public interface IFormationService {
    ResponseFormationDto create(RequestFormationDto dto);
    Page<ResponseFormationDto> listByUtilisateur(Long utilisateurId, int page, int size);
    ResponseFormationDto getById(Long id);
    ResponseFormationDto update(Long formationId, RequestFormationDto dto);
    void delete(Long formationId);
}
