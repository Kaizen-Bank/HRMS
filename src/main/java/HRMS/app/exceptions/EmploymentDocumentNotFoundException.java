package HRMS.app.exceptions;

public class EmploymentDocumentNotFoundException extends RuntimeException {
    public EmploymentDocumentNotFoundException(String message) {
        super(message);
    }
}
