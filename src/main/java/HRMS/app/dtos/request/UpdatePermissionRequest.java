package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdatePermissionRequest(
        @NotBlank String code,
        String description
) {}
