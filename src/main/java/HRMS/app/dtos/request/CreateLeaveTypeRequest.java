package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateLeaveTypeRequest(
        @NotBlank
        String name,
        @PositiveOrZero
        int defaultDays,
        boolean requiresDocument
) {}
