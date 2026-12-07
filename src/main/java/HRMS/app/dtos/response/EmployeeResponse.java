package HRMS.app.dtos.response;

import HRMS.app.data.Enum.EmployeeStatus;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String staffNumber,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String email,
        LocalDate hireDate,
        EmployeeStatus status,
        Long departmentId,
        Long positionId,
        Long supervisorId
) {}
