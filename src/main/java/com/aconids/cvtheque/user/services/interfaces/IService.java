package com.aconids.cvtheque.user.services.interfaces;

import com.aconids.cvtheque.user.resources.requests.RequestServiceDto;
import com.aconids.cvtheque.user.resources.responses.*;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IService {
    ResponseServiceDto create(RequestServiceDto dto);
    ResponseServiceDto update(Long id, RequestServiceDto dto);
    void delete(Long id);
    ResponseServiceDto getById(Long id);
    Page<ResponseServiceDto> list(int page, int size);

    List<ResponseServiceDto> listChildren(Long parentId);
    ResponseServiceNodeDto getTree(Long rootId);

}
