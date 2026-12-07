package HRMS.app.dtos.response;

import HRMS.app.data.Enum.LeaveStatus;
import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        LocalDate startDate,
        LocalDate endDate,
        int daysRequested,
        LeaveStatus status,
        Long approvalRequestId,
        Long leaveTypeId
) {}
