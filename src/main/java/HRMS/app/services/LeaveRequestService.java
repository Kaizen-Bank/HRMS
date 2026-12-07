package HRMS.app.services;

import HRMS.app.dtos.request.CreateLeaveRequestRequest;
import HRMS.app.dtos.request.UpdateLeaveRequestRequest;
import HRMS.app.dtos.response.LeaveRequestResponse;
import HRMS.app.data.Enum.LeaveStatus;

import java.util.List;

public interface LeaveRequestService {
    LeaveRequestResponse create(CreateLeaveRequestRequest request);
    LeaveRequestResponse getById(Long id);
    List<LeaveRequestResponse> getAll();
    LeaveRequestResponse update(Long id, UpdateLeaveRequestRequest request);
    void delete(Long id);

    LeaveRequestResponse updateStatus(Long id, LeaveStatus status);

    List<LeaveRequestResponse> getAllByStatus(LeaveStatus value);
}
