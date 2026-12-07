package HRMS.app.dtos.request;

import HRMS.app.data.Enum.CalcType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateAllowanceRequest(
        @NotBlank
        String name,

        @NotNull
        CalcType calcType,

        @NotNull
        @PositiveOrZero
        BigDecimal amount,
        boolean taxable,

        @NotNull
        Long salaryStructureId
) {}
