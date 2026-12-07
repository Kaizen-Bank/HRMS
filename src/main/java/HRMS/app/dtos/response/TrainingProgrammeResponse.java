package HRMS.app.dtos.response;

import java.time.LocalDate;

public record TrainingProgrammeResponse(
        Long id,
        String title,
        String provider,
        LocalDate startDate,
        int capacity
) {}
