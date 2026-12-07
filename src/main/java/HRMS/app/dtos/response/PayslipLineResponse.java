package HRMS.app.dtos.response;

import HRMS.app.data.Enum.LineType;
import java.math.BigDecimal;

public record PayslipLineResponse(
        Long id,
        String description,
        LineType lineType,
        BigDecimal amount
) {
}
