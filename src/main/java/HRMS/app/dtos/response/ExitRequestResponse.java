package HRMS.app.dtos.response;

import HRMS.app.data.Enum.ExitType;
import HRMS.app.data.Enum.ApprovalStatus;
import java.time.LocalDate;

public record ExitRequestResponse(
        Long id,
        Long employeeId,
        ExitType exitType,
        LocalDate lastWorkingDay,
        ApprovalStatus status
) {}
