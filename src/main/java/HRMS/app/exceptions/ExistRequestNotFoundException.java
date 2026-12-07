package HRMS.app.exceptions;

public class ExistRequestNotFoundException extends RuntimeException {
    public ExistRequestNotFoundException(String message) {
        super(message);
    }
}
