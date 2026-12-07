package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateApprovalRequestRequest(
        @NotNull
        Long workflowId,
        @NotBlank
        String entityType,
        @NotNull
        Long entityId
) {}
