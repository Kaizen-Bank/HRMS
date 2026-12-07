package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

public record CreateVacancyRequest(
        @NotBlank
        String title,
        @NotNull
        Long positionId,
        @PositiveOrZero
        int openings,
        LocalDate closeDate
) {}
