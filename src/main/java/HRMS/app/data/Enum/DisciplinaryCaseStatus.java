package HRMS.app.data.Enum;

public enum DisciplinaryCaseStatus {
    OPEN, UNDER_REVIEW, RESOLVED, CLOSED;

    public boolean canTransitionTo(DisciplinaryCaseStatus next) {
        return switch (this) {
            case OPEN -> next == UNDER_REVIEW;
            case UNDER_REVIEW -> next == RESOLVED || next == CLOSED;
            case RESOLVED -> next == CLOSED;
            case CLOSED -> false;
        };
    }
}
