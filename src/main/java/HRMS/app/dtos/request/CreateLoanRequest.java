package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateLoanRequest(
        @NotNull
        Long employeeId,
        @NotNull
        @PositiveOrZero
        BigDecimal principal,
        @PositiveOrZero
        int tenureMonths
) {}
