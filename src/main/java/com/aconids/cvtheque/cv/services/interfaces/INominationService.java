package com.aconids.cvtheque.cv.services.interfaces;

import com.aconids.cvtheque.cv.resources.requests.RequestNominationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseNominationDto;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface INominationService {
    ResponseNominationDto create(RequestNominationDto dto);
    Page<ResponseNominationDto> listByUtilisateur(Long utilisateurId, int page, int size);
    List<ResponseNominationDto> listByUtilisateurAndPeriode(Long utilisateurId, LocalDate start, LocalDate end);
    ResponseNominationDto getById(Long id);
    ResponseNominationDto update(Long nominationId, RequestNominationDto dto);
    void delete(Long nominationId);
}
