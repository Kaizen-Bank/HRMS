package HRMS.app.exceptions;

public class KPINotFoundException extends RuntimeException {
    public KPINotFoundException(String message) {
        super(message);
    }
}
