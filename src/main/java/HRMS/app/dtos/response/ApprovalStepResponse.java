package HRMS.app.dtos.response;

import HRMS.app.data.Enum.ApprovalStatus;
import java.time.LocalDateTime;

public record ApprovalStepResponse(
        Long id,
        int stepOrder,
        Long approvalId,
        ApprovalStatus decision,
        LocalDateTime decidedAt
) {
}
