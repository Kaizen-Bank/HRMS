package HRMS.app.dtos.response;

public record LeaveTypeResponse(
        Long id,
        String name,
        int defaultDays,
        boolean paid,
        boolean requiresDocument
) {}
