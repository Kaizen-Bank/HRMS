package HRMS.app.dtos.request;

import HRMS.app.data.Enum.EmploymentType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateEmployeeRecordRequest(
        @NotNull
        EmploymentType employmentType,
        @NotNull
        LocalDate startDate,
        LocalDate endDate,
        String changeReason,
        @NotNull
        Long employeeId
) {}
