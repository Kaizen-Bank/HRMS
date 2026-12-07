package HRMS.app.exceptions;

public class EmployeeRecordNotFoundException extends RuntimeException {
    public EmployeeRecordNotFoundException(String message) {
        super(message);
    }
}
