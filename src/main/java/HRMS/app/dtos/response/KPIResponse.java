package HRMS.app.dtos.response;

import java.math.BigDecimal;

public record KPIResponse(
        Long id,
        String title,
        BigDecimal weight,
        BigDecimal target,
        BigDecimal actualScore
) {
}
