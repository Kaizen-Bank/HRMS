package HRMS.app.data.Enum;

public enum ActionType {
    QUERY, WARNING, SUSPENSION, DISMISSAL;

    public boolean canEscalateTo(ActionType next) {
        return next != null && ordinal() + 1 == next.ordinal();
    }
}
