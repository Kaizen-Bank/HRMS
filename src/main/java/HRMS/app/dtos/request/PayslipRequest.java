package HRMS.app.dtos.request;

import java.math.BigDecimal;

public record PayslipRequest(
        Long employeeId,
        BigDecimal grossPay,
        BigDecimal totalDeductions,
        BigDecimal netPay
) {
}
