package HRMS.app.dtos.response;

import java.util.List;

public record ApprovalWorkflowResponse(
        Long id,
        String name,
        String moduleCode,
        boolean active,
        List<WorkflowStepResponse> steps
) {}
