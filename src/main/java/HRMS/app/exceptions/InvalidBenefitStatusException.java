package HRMS.app.exceptions;

public class InvalidBenefitStatusException extends RuntimeException {
    public InvalidBenefitStatusException(String message) {
        super(message);
    }
}
