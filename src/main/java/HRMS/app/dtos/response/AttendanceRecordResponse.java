package HRMS.app.dtos.response;

import HRMS.app.data.Enum.AttendanceStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceRecordResponse(
        Long id,
        Long employeeId,
        LocalDate date,
        LocalTime clockIn,
        LocalTime clockOut,
        AttendanceStatus status
) {}
