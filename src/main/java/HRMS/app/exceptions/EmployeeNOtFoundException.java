package HRMS.app.exceptions;

public class EmployeeNOtFoundException extends RuntimeException {
    public EmployeeNOtFoundException(String message) {
        super(message);
    }
}
