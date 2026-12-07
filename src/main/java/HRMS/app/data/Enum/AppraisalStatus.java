package HRMS.app.data.Enum;

public enum AppraisalStatus {
    DRAFT, SUBMITTED, IN_REVIEW, COMPLETED;

    public boolean canTransitionTo(AppraisalStatus next) {
        return switch (this) {
            case DRAFT -> next == SUBMITTED;
            case SUBMITTED -> next == IN_REVIEW;
            case IN_REVIEW -> next == COMPLETED;
            case COMPLETED -> false;
        };
    }
}
