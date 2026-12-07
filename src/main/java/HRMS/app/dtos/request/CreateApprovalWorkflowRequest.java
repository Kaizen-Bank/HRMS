package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record CreateApprovalWorkflowRequest(
        @NotBlank
        String name,
        @NotBlank
        String moduleCode,
        boolean active
) {}
