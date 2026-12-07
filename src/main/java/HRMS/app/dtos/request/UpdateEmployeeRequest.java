package HRMS.app.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record UpdateEmployeeRequest(
        @NotBlank
        String staffNumber,
        @NotBlank
        String firstName,
        @NotBlank
        String lastName,
        @NotNull
        LocalDate dateOfBirth,
        @NotBlank
        @Email
        String email,
        @NotNull
        LocalDate hireDate,
        @NotNull
        Long departmentId,
        @NotNull
        Long positionId,
        Long supervisorId
) {}
