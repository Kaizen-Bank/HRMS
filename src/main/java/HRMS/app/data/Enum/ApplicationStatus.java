package HRMS.app.data.Enum;

public enum ApplicationStatus {
    SUBMITTED, SHORTLISTED, INTERVIEWED, OFFERED, REJECTED;

    public boolean canTransitionTo(ApplicationStatus next) {
        if (next == null || this == REJECTED) return false;
        if (next == REJECTED) return this != REJECTED;
        return switch (this) {
            case SUBMITTED -> next == SHORTLISTED;
            case SHORTLISTED -> next == INTERVIEWED;
            case INTERVIEWED -> next == OFFERED;
            case OFFERED, REJECTED -> false;
        };
    }
}
