package com.aconids.cvtheque.user.services.interfaces;
import com.aconids.cvtheque.user.resources.requests.RequestEtatCivilDto;
import com.aconids.cvtheque.user.resources.responses.ResponseEtatCivilDto;
import org.springframework.data.domain.Page;

public interface IEtatCivilService {
    ResponseEtatCivilDto create(RequestEtatCivilDto dto);
    ResponseEtatCivilDto update(Long id, RequestEtatCivilDto dto);
    void delete(Long id);
    ResponseEtatCivilDto getById(Long id);
    Page<ResponseEtatCivilDto> list(int page, int size);

}