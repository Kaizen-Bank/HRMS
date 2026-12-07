package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateLeaveBalanceRequest(
        @NotNull
        Long employeeId,
        @PositiveOrZero
        int year,
        @PositiveOrZero
        int entitled,
        @NotNull
        Long leaveTypeId
) {}
