package HRMS.app.exceptions;

public class LoanRepaymentNotFoundException extends RuntimeException {
    public LoanRepaymentNotFoundException(String message) {
        super(message);
    }
}
