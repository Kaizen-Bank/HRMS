package HRMS.app.services;

import HRMS.app.dtos.request.CreateLeaveRequestRequest;
import HRMS.app.dtos.request.UpdateLeaveRequestRequest;
import HRMS.app.dtos.response.LeaveRequestResponse;

import java.util.List;

public interface LeaveRequest {

    LeaveRequestResponse create(CreateLeaveRequestRequest request);

    LeaveRequestResponse getById(Long id);

    List<LeaveRequestResponse> getAll();

    LeaveRequestResponse update(Long id, UpdateLeaveRequestRequest request);

    void delete(Long id);
}
