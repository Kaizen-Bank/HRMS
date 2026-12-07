package HRMS.app.dtos.request;

import jakarta.validation.constraints.PositiveOrZero;

public record CreatePayrollRunRequest(
        @PositiveOrZero
        int periodMonth,
        @PositiveOrZero
        int periodYear
) {}
