package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateBenefitRequest(
        @NotBlank
        String name,
        @NotNull
        @PositiveOrZero
        BigDecimal value,
        String eligibility
) {}
