package com.aconids.cvtheque.cv.services.interfaces;

import com.aconids.cvtheque.cv.resources.requests.RequestExperienceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseExperienceDto;
import org.springframework.data.domain.Page;

public interface IExperienceService {
    ResponseExperienceDto create(RequestExperienceDto dto);
    Page<ResponseExperienceDto> listByUtilisateur(Long utilisateurId, int page, int size);
    ResponseExperienceDto getById(Long id);
    ResponseExperienceDto update(Long experienceId, RequestExperienceDto dto);
    void delete(Long experienceId);
}
