package HRMS.app.dtos.request;

import java.time.LocalDate;

public record EmployeeBenefitRequest(
        Long employeeId,
        LocalDate assignedDate
) {
}
