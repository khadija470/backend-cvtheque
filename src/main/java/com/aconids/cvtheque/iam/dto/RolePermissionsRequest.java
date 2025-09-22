package com.aconids.cvtheque.iam.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record RolePermissionsRequest(
        @NotNull List<@NotBlank String> codes
) {}

