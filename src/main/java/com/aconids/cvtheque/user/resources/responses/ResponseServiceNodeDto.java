package com.aconids.cvtheque.user.resources.responses;
import java.util.List;
public record ResponseServiceNodeDto(
        Long id, String code, String nom, String sigle, String direction,
        List<ResponseServiceNodeDto> enfants
) { }