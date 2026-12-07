package HRMS.app.exceptions;

public class ApprovalRequestNotFoundException extends RuntimeException {
    public ApprovalRequestNotFoundException(String message) {
        super(message);
    }
}
