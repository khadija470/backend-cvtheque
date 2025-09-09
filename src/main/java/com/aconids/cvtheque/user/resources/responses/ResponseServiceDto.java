package com.aconids.cvtheque.user.resources.responses;

public record ResponseServiceDto(
        Long id, String code, String nom, String sigle, String direction,
        Long parentId, int childrenCount
) { }
