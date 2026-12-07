package HRMS.app.dtos.request;

public record NotificationRequest(
        Long recipientId,
        String title,
        String message,
        boolean read
) {
}
