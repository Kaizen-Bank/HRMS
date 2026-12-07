package HRMS.app.services;

import HRMS.app.dtos.request.CreateApprovalWorkflowRequest;
import HRMS.app.dtos.request.UpdateApprovalWorkflowRequest;
import HRMS.app.dtos.response.ApprovalWorkflowResponse;

import java.util.List;

public interface ApprovalWorkflowService {

    ApprovalWorkflowResponse create(CreateApprovalWorkflowRequest request);

    ApprovalWorkflowResponse getById(Long id);

    List<ApprovalWorkflowResponse> getAll();

    ApprovalWorkflowResponse update(Long id, UpdateApprovalWorkflowRequest request);

    void delete(Long id);
}
