package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDisciplinaryCaseRequest(
        @NotNull
        Long employeeId,
        @NotBlank
        String caseType
) {}
