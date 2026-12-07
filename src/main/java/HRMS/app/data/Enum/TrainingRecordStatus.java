package HRMS.app.data.Enum;

public enum TrainingRecordStatus {
    REQUESTED, ENROLLED, IN_PROGRESS, COMPLETED, CANCELLED;

    public boolean canTransitionTo(TrainingRecordStatus next) {
        return switch (this) {
            case REQUESTED -> next == ENROLLED || next == CANCELLED;
            case ENROLLED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == COMPLETED || next == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
