package HRMS.app.dtos.response;

import HRMS.app.data.Enum.CalcType;
import java.math.BigDecimal;

public record DeductionResponse(
        Long id,
        String name,
        CalcType calcType,
        BigDecimal amount,
        boolean statutory,
        Long salaryStructureId
) {}
