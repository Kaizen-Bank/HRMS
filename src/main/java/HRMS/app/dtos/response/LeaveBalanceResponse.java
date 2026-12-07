package HRMS.app.dtos.response;

public record LeaveBalanceResponse(
        Long id,
        Long employeeId,
        int year,
        int entitled,
        int taken
) {}
