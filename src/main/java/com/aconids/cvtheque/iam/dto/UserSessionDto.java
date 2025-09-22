package com.aconids.cvtheque.iam.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public record UserSessionDto(
        String login,
        String firstName,
        String lastName,
        String email,
        List<String> roles,                    // ex: groupes SCIM visibles
        Map<String, Object> permissions,      // arborescence calculée depuis les rôles
        Long serviceId,
        Long userId
) implements Serializable {}
