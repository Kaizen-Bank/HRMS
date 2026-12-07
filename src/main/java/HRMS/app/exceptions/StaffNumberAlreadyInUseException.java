package HRMS.app.exceptions;

public class StaffNumberAlreadyInUseException extends RuntimeException {
    public StaffNumberAlreadyInUseException(String message) {
        super(message);
    }
}
