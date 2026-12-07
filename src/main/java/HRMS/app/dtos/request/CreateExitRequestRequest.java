package HRMS.app.dtos.request;

import HRMS.app.data.Enum.ExitType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateExitRequestRequest(
        @NotNull
        Long employeeId,
        @NotNull
        ExitType exitType,
        @NotNull
        LocalDate lastWorkingDay
) {}
