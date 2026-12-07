package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateDepartmentRequest(
        @NotBlank String code,
        @NotBlank String name,
        Long headEmployeeId,
        Long parentId
) {}
