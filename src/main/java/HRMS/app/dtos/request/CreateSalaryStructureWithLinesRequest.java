package HRMS.app.dtos.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateSalaryStructureWithLinesRequest(
        @NotNull Long gradeId,
        @NotNull @Positive BigDecimal basicSalary,
        @NotNull LocalDate effectiveFrom,
        @Valid List<CreateAllowanceRequest> allowances,
        @Valid List<CreateDeductionRequest> deductions
) {}
