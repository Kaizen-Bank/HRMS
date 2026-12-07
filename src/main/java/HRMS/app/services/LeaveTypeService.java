package HRMS.app.services;

import HRMS.app.dtos.request.CreateLeaveTypeRequest;
import HRMS.app.dtos.request.UpdateLeaveTypeRequest;
import HRMS.app.dtos.response.LeaveTypeResponse;

import java.util.List;

public interface LeaveTypeService {
    LeaveTypeResponse create(CreateLeaveTypeRequest request);
    LeaveTypeResponse getById(Long id);
    List<LeaveTypeResponse> getAll();
    LeaveTypeResponse update(Long id, UpdateLeaveTypeRequest request);
    void delete(Long id);
}
