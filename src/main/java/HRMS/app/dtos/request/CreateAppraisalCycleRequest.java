package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateAppraisalCycleRequest(
        @NotBlank
        String name,
        @NotNull
        LocalDate startDate,
        LocalDate endDate
) {}
