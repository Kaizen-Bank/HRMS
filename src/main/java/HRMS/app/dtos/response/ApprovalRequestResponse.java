package HRMS.app.dtos.response;

import HRMS.app.data.Enum.ApprovalStatus;
import java.util.List;

public record ApprovalRequestResponse(
        Long id,
        Long workflowId,
        String entityType,
        Long entityId,
        Long requesterId,
        ApprovalStatus status,
        List<ApprovalStepResponse> steps
) {}
