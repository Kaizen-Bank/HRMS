package HRMS.app.dtos.request;

import HRMS.app.data.Enum.ApprovalStatus;
import java.time.LocalDateTime;

public record ApprovalStepRequest(
        int stepOrder,
        Long approvalId,
        ApprovalStatus decision,
        LocalDateTime decidedAt
) {
}
