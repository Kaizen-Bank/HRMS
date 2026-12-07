package HRMS.app.data.Enum;

public enum EmployeeBenefitStatus {
    ACTIVE, SUSPENDED, ENDED;

    public boolean canTransitionTo(EmployeeBenefitStatus next) {
        return switch (this) {
            case ACTIVE -> next == SUSPENDED || next == ENDED;
            case SUSPENDED -> next == ACTIVE || next == ENDED;
            case ENDED -> false;
        };
    }
}
