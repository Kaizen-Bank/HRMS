package HRMS.app.exceptions;

public class ClearanceItemNotFoundException extends RuntimeException {
    public ClearanceItemNotFoundException(String message) {
        super(message);
    }
}
