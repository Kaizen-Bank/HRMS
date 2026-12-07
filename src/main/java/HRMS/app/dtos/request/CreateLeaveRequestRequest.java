package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateLeaveRequestRequest(
        @NotNull
        Long employeeId,
        @NotNull
        LocalDate startDate,
        LocalDate endDate,
        @NotNull
        Long leaveTypeId
) {}
