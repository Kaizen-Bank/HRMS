package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;

public record CreateAppraisalRequest(
        @NotNull
        Long employeeId,
        @NotNull
        Long appraiserId,
        @NotNull
        Long cycleId
) {}
