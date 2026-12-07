package HRMS.app.services;

import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.dtos.request.CreateApprovalRequestRequest;
import HRMS.app.dtos.request.UpdateApprovalRequestRequest;
import HRMS.app.dtos.response.ApprovalRequestResponse;

import java.util.List;

public interface ApprovalRequestService {

    ApprovalRequestResponse create(CreateApprovalRequestRequest request);

    ApprovalRequestResponse getById(Long id);

    List<ApprovalRequestResponse> getAll();

    ApprovalRequestResponse update(Long id, UpdateApprovalRequestRequest request);

    void delete(Long id);

    List<ApprovalRequestResponse> getAllByStatus(ApprovalStatus value);

    ApprovalRequestResponse changeStatus(Long id, ApprovalStatus status);
}
