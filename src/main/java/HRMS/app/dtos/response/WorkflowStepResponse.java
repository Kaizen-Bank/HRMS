package HRMS.app.dtos.response;

public record WorkflowStepResponse(
        Long id,
        int stepOrder,
        String approverRole,
        int slaHours
) {
}
