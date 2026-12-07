package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateAttendanceRecordRequest(
        @NotNull Long employeeId,
        @NotNull LocalDate date,
        LocalTime clockIn,
        LocalTime clockOut
) {}
