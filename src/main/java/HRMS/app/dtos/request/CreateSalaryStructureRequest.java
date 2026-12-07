package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateSalaryStructureRequest(
        @NotNull Long gradeId,
        @NotNull @PositiveOrZero BigDecimal basicSalary,
        @NotNull LocalDate effectiveFrom,
        boolean active
) {}
