package HRMS.app.dtos.request;

import HRMS.app.data.Enum.LineType;
import java.math.BigDecimal;

public record PayslipLineRequest(
        String description,
        LineType lineType,
        BigDecimal amount
) {
}
