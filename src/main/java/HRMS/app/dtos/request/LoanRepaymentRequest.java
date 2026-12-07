package HRMS.app.dtos.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanRepaymentRequest(
        LocalDate dueDate,
        BigDecimal amount,
        boolean paid,
        Long payrollRunId
) {
}
