package HRMS.app.dtos.response;

import java.math.BigDecimal;

public record GradeResponse(
        Long id,
        String code,
        int level,
        BigDecimal minSalary,
        BigDecimal maxSalary
) {}
