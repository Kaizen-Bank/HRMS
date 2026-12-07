package HRMS.app.data.Enum;

public enum LoanStatus {
    REQUESTED, APPROVED, ACTIVE, CLEARED, REJECTED;

    public boolean canTransitionTo(LoanStatus next) {
        return switch (this) {
            case REQUESTED -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == ACTIVE;
            case ACTIVE -> next == CLEARED;
            case CLEARED, REJECTED -> false;
        };
    }
}
