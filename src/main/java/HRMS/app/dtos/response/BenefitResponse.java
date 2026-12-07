package HRMS.app.dtos.response;

import java.math.BigDecimal;

public record BenefitResponse(
        Long id,
        String name,
        BigDecimal value,
        String eligibility
) {}
