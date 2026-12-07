package HRMS.app.dtos.response;

public record PositionResponse(
        Long id,
        String title,
        String description,
        boolean managerial,
        Long gradeId
) {}
