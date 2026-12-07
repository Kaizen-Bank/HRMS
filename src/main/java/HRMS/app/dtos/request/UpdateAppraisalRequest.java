package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;

public record UpdateAppraisalRequest(
        @NotNull Long employeeId,
        @NotNull Long appraiserId,
        @NotNull Long cycleId
) {}
