package HRMS.app.exceptions;

public class PayslipLineNotFoundException extends RuntimeException {
    public PayslipLineNotFoundException(String message) {
        super(message);
    }
}
