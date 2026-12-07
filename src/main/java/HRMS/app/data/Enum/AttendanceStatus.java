package HRMS.app.data.Enum;

import java.time.LocalTime;

public enum AttendanceStatus {
    PRESENT, LATE, ABSENT, ON_LEAVE;

    public static AttendanceStatus fromClockIn(LocalTime clockIn, LocalTime expectedStart, boolean onApprovedLeave) {
        if (onApprovedLeave) return ON_LEAVE;
        if (clockIn == null) return ABSENT;
        if (expectedStart != null && clockIn.isAfter(expectedStart)) return LATE;
        return PRESENT;
    }
}
