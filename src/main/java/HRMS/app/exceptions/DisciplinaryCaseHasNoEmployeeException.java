package HRMS.app.exceptions;

public class DisciplinaryCaseHasNoEmployeeException extends RuntimeException {
    public DisciplinaryCaseHasNoEmployeeException(String message) {
        super(message);
    }
}
