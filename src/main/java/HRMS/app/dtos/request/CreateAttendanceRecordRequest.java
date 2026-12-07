package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateAttendanceRecordRequest(
        @NotNull
        Long employeeId,
        @NotNull
        LocalDate date,
        LocalTime clockIn,
        LocalTime clockOut
) {}
