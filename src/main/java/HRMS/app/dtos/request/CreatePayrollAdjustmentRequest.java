package HRMS.app.dtos.request;

import HRMS.app.data.Enum.AdjustmentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePayrollAdjustmentRequest(
        @NotNull
        Long employeeId,
        @NotNull
        AdjustmentType adjustmentType,
        @NotNull
        @PositiveOrZero
        BigDecimal amount,
        @NotNull
        LocalDate effectiveDate
) {}
