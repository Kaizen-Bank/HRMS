package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

public record CreateTrainingProgrammeRequest(
        @NotBlank String title,
        String provider,
        @NotNull LocalDate startDate,
        @PositiveOrZero int capacity
) {}
