package HRMS.app.data.Enum;

public enum MovementType {
    PROMOTION, TRANSFER, DEMOTION, SALARY_CHANGE, REASSIGNMENT;

    public boolean changesPosition() {
        return switch (this) {
            case PROMOTION, TRANSFER, DEMOTION, REASSIGNMENT -> true;
            case SALARY_CHANGE -> false;
        };
    }

    public boolean hasValidPositionReferences(Long fromPositionId, Long toPositionId) {
        if (this == SALARY_CHANGE) return fromPositionId == null && toPositionId == null;
        return fromPositionId != null && toPositionId != null && !fromPositionId.equals(toPositionId);
    }
}
