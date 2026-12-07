package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateGradeRequest(
        @NotBlank
        String code,
        @PositiveOrZero
        int level,
        @NotNull @PositiveOrZero
        BigDecimal minSalary,
        @NotNull
        @PositiveOrZero
        BigDecimal maxSalary
) {}
