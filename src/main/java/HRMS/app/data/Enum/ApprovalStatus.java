package HRMS.app.data.Enum;

public enum ApprovalStatus {
    PENDING, APPROVED, REJECTED, ESCALATED, CANCELLED;

    public boolean canTransitionTo(ApprovalStatus next) {
        if (this == PENDING) {
            return next == APPROVED || next == REJECTED || next == ESCALATED || next == CANCELLED;
        }
        if (this == ESCALATED) {
            return next == APPROVED || next == REJECTED || next == CANCELLED;
        }
        return false;
    }
}
