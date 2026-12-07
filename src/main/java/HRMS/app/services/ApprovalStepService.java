package HRMS.app.services;

import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.dtos.request.ApprovalStepRequest;
import HRMS.app.dtos.request.ApprovalStepRequest;
import HRMS.app.dtos.response.ApprovalStepResponse;

import java.util.List;

public interface ApprovalStepService {

    ApprovalStepResponse create(ApprovalStepRequest request);

    ApprovalStepResponse getById(Long id);

    List<ApprovalStepResponse> getAll();

    ApprovalStepResponse update(Long id, ApprovalStepRequest request);

    void delete(Long id);

    List<ApprovalStepResponse> getAllByDecision(ApprovalStatus value);
}
