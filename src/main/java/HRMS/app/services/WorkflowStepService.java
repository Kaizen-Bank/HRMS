package HRMS.app.services;

import HRMS.app.dtos.request.WorkflowStepRequest;
import HRMS.app.dtos.request.WorkflowStepRequest;
import HRMS.app.dtos.response.WorkflowStepResponse;

import java.util.List;

public interface WorkflowStepService {
    WorkflowStepResponse create(WorkflowStepRequest request);
    WorkflowStepResponse getById(Long id);
    List<WorkflowStepResponse> getAll();
    WorkflowStepResponse update(Long id, WorkflowStepRequest request);
    void delete(Long id);
}
