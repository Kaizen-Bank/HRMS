package HRMS.app.dtos.response;

import HRMS.app.data.Enum.EmploymentType;
import java.time.LocalDate;

public record EmployeeRecordResponse(
        Long id,
        EmploymentType employmentType,
        LocalDate startDate,
        LocalDate endDate,
        String changeReason
) {}
