package HRMS.app.data.Enum;

import java.time.LocalDate;

public enum EmploymentType {
    PERMANENT, CONTRACT, PROBATION;

    public boolean isValidPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || (endDate != null && endDate.isBefore(startDate))) return false;
        return switch (this) {
            case PERMANENT -> true;
            case CONTRACT, PROBATION -> endDate != null;
        };
    }
}
