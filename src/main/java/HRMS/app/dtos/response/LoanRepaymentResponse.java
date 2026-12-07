package HRMS.app.dtos.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanRepaymentResponse(
        Long id,
        LocalDate dueDate,
        BigDecimal amount,
        boolean paid,
        Long payrollRunId
) {
}
