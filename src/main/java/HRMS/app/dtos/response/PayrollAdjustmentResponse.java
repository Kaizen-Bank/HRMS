package HRMS.app.dtos.response;

import HRMS.app.data.Enum.AdjustmentType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PayrollAdjustmentResponse(
        Long id,
        Long employeeId,
        AdjustmentType adjustmentType,
        BigDecimal amount,
        LocalDate effectiveDate
) {}
