package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateNotificationTemplateRequest(
        @NotBlank String code,
        @NotBlank String subject,
        @NotBlank String body
) {}
