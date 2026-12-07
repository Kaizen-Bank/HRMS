package HRMS.app.exceptions;

public class EmployeeHasExitedException extends RuntimeException {
    public EmployeeHasExitedException(String message) {
        super(message);
    }
}
