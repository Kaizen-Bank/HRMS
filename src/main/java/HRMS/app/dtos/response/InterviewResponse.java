package HRMS.app.dtos.response;

import java.time.LocalDateTime;

public record InterviewResponse(
        Long id,
        LocalDateTime scheduledAt,
        String panel,
        int score,
        String outcome
) {}
