package HRMS.app.dtos.response;

public record NotificationResponse(
        Long id,
        Long recipientId,
        String title,
        String message,
        boolean read
) {
}
