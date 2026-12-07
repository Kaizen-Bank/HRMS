package HRMS.app.dtos.response;

import HRMS.app.data.Enum.VacancyStatus;
import java.time.LocalDate;

public record VacancyResponse(
        Long id,
        String title,
        Long positionId,
        int openings,
        LocalDate closeDate,
        VacancyStatus status
) {}
