package HRMS.app.data.Enum;

public enum PayrollStatus {
    DRAFT, PENDING_APPROVAL, APPROVED, LOCKED, REVERSED;

    public boolean canTransitionTo(PayrollStatus next) {
        if (next == REVERSED) return this == APPROVED || this == LOCKED;
        return switch (this) {
            case DRAFT -> next == PENDING_APPROVAL;
            case PENDING_APPROVAL -> next == APPROVED;
            case APPROVED -> next == LOCKED;
            case LOCKED, REVERSED -> false;
        };
    }
}
