package HRMS.app.dtos.request;

public record WorkflowStepRequest(
        int stepOrder,
        String approverRole,
        int slaHours
) {
}
