package HRMS.app.dtos.response;

import HRMS.app.data.Enum.AppraisalStatus;
import java.math.BigDecimal;

public record AppraisalResponse(
        Long id,
        Long employeeId,
        Long appraiserId,
        BigDecimal overallRating,
        AppraisalStatus status,
        Long cycleId
) {}
