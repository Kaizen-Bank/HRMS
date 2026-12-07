package HRMS.app.dtos.request;

import jakarta.validation.constraints.PositiveOrZero;

public record UpdatePayrollRunRequest(
        @PositiveOrZero int periodMonth,
        @PositiveOrZero int periodYear
) {}
