package HRMS.app.dtos.response;

import java.time.LocalDate;

public record AppraisalCycleResponse(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate
) {}
