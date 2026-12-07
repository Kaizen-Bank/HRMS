package HRMS.app.dtos.response;

import HRMS.app.data.Enum.PayrollStatus;
import java.math.BigDecimal;

public record PayrollRunResponse(
        Long id,
        int periodMonth,
        int periodYear,
        PayrollStatus status,
        BigDecimal totalNet
) {}
