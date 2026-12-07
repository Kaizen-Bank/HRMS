package HRMS.app.exceptions;

public class MovementRecordNotFoundException extends RuntimeException {
    public MovementRecordNotFoundException(String message) {
        super(message);
    }
}
