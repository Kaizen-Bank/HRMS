package HRMS.app.exceptions;

public class NotificationTemplateNotFoundException extends RuntimeException {
    public NotificationTemplateNotFoundException(String message) {
        super(message);
    }
}
