package HRMS.app.dtos.response;

import java.math.BigDecimal;

public record PayslipResponse(
        Long id,
        Long employeeId,
        BigDecimal grossPay,
        BigDecimal totalDeductions,
        BigDecimal netPay
) {
}
