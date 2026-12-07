package HRMS.app.exceptions;

public class AttendanceRecordNotFoundException extends RuntimeException {
    public AttendanceRecordNotFoundException(String message) {
        super(message);
    }
}
