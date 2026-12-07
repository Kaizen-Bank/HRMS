package HRMS.app.data.Enum;

import java.time.LocalDate;

public enum ExitType {
    RESIGNATION, RETIREMENT, TERMINATION;

    public boolean isEffectiveOn(LocalDate lastWorkingDay, LocalDate today) {
        if (lastWorkingDay == null || today == null) return false;
        return switch (this) {
            case RESIGNATION, RETIREMENT -> !lastWorkingDay.isAfter(today);
            case TERMINATION -> true;
        };
    }
}
