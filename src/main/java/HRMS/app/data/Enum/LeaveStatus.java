package HRMS.app.data.Enum;

public enum LeaveStatus {
    PENDING, APPROVED, REJECTED, CANCELLED;

    public boolean canTransitionTo(LeaveStatus next) {
        return this == PENDING && (next == APPROVED || next == REJECTED || next == CANCELLED);
    }
}
