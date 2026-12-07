package HRMS.app.dtos.response;

public record NotificationTemplateResponse(
        Long id,
        String code,
        String subject,
        String body
) {}
