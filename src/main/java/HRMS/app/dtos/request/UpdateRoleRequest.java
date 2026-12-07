package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateRoleRequest(
        @NotBlank
        String name,
        String description
) {}
