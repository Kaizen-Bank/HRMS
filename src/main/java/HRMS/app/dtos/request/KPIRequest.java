package HRMS.app.dtos.request;

import java.math.BigDecimal;

public record KPIRequest(
        String title,
        BigDecimal weight,
        BigDecimal target,
        BigDecimal actualScore
) {
}
