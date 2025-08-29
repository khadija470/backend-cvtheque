package com.aconids.cvtheque.cv.services.interfaces;

import com.aconids.cvtheque.cv.resources.requests.RequestCompetenceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseCompetenceDto;
import org.springframework.data.domain.Page;

public interface ICompetenceService {
    ResponseCompetenceDto create(RequestCompetenceDto dto);
    Page<ResponseCompetenceDto> listByUtilisateur(Long utilisateurId, int page, int size);
    ResponseCompetenceDto getById(Long id);
    ResponseCompetenceDto update(Long competenceId, RequestCompetenceDto dto);
    void delete(Long competenceId);
}
