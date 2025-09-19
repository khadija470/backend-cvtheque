package com.aconids.cvtheque.iam.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RoleDto(
        @NotBlank @Size(max = 128) String name,     // displayName du groupe SCIM
        List<@NotBlank String> users,               // usernames à ajouter au groupe
        List<@NotBlank String> permissions
) {}
