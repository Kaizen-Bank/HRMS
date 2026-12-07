package HRMS.app.exceptions;

public class ApprovalStepNotFoundException extends RuntimeException {
    public ApprovalStepNotFoundException(String message) {
        super(message);
    }
}
