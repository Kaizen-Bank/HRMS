package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record CreatePermissionRequest(
        @NotBlank
        String code,
        String description
) {}
