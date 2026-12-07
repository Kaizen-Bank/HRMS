package HRMS.app.dtos.response;

import HRMS.app.data.Enum.EmployeeBenefitStatus;
import java.time.LocalDate;

public record EmployeeBenefitResponse(
        Long id,
        Long employeeId,
        LocalDate assignedDate,
        EmployeeBenefitStatus status
) {
}
