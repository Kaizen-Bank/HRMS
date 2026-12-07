package HRMS.app.data.Enum;

public enum EmployeeStatus {
    ACTIVE, ON_LEAVE, SUSPENDED, EXITED;

    public boolean canTransitionTo(EmployeeStatus next) {
        if (next == null) return false;
        if (this == next) return true;
        if (this == EXITED) return false;
        if (next == EXITED) return true;
        return switch (this) {
            case ACTIVE -> next == ON_LEAVE || next == SUSPENDED;
            case ON_LEAVE -> next == ACTIVE;
            case SUSPENDED -> next == ACTIVE;
            case EXITED -> false;
        };
    }
}
