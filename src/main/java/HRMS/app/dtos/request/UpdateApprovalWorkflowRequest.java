package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateApprovalWorkflowRequest(
        @NotBlank String name,
        @NotBlank String moduleCode,
        boolean active
) {}
