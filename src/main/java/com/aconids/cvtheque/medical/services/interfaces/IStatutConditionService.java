package com.aconids.cvtheque.medical.services.interfaces;
import com.aconids.cvtheque.medical.resources.requests.RequestStatutConditionDto;
import com.aconids.cvtheque.medical.resources.responses.ResponseStatutConditionDto;
import org.springframework.data.domain.Page;

public interface IStatutConditionService {
    ResponseStatutConditionDto create(RequestStatutConditionDto dto);
    ResponseStatutConditionDto update(Long id, RequestStatutConditionDto dto);
    void delete(Long id);
    ResponseStatutConditionDto getById(Long id);
    Page<ResponseStatutConditionDto> list(int page, int size);

}