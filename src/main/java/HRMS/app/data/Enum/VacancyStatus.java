package HRMS.app.data.Enum;

public enum VacancyStatus {
    OPEN, ON_HOLD, CLOSED;

    public boolean canTransitionTo(VacancyStatus next) {
        return switch (this) {
            case OPEN -> next == ON_HOLD || next == CLOSED;
            case ON_HOLD -> next == OPEN || next == CLOSED;
            case CLOSED -> false;
        };
    }
}
