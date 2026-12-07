package HRMS.app.exceptions;

public class BenefitNotFoundException extends RuntimeException {
    public BenefitNotFoundException(String message) {
        super(message);
    }
}
