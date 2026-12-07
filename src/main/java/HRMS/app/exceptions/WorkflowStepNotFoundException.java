package HRMS.app.exceptions;

public class WorkflowStepNotFoundException extends RuntimeException {
    public WorkflowStepNotFoundException(String message) {
        super(message);
    }
}
