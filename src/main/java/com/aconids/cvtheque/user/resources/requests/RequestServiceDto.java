package com.aconids.cvtheque.user.resources.requests;

import jakarta.validation.constraints.NotBlank;
public record RequestServiceDto(
        @NotBlank String code,
        @NotBlank String nom,
        String sigle,
        String direction,
        Long parentId
) { }
