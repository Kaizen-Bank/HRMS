package HRMS.app.dtos.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryStructureResponse(
        Long id,
        Long gradeId,
        BigDecimal basicSalary,
        LocalDate effectiveFrom,
        boolean active
) {}
