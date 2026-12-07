package HRMS.app.services;

import HRMS.app.dtos.request.CreateLeaveBalanceRequest;
import HRMS.app.dtos.request.UpdateLeaveBalanceRequest;
import HRMS.app.dtos.response.LeaveBalanceResponse;

import java.util.List;

public interface LeaveBalanceService {
    LeaveBalanceResponse create(CreateLeaveBalanceRequest request);
    LeaveBalanceResponse getById(Long id);
    List<LeaveBalanceResponse> getAll();
    LeaveBalanceResponse update(Long id, UpdateLeaveBalanceRequest request);
    void delete(Long id);
}
