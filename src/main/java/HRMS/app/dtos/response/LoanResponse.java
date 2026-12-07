package HRMS.app.dtos.response;

import HRMS.app.data.Enum.LoanStatus;
import java.math.BigDecimal;

public record LoanResponse(
        Long id,
        Long employeeId,
        BigDecimal principal,
        int tenureMonths,
        BigDecimal outstanding,
        LoanStatus status
) {}
