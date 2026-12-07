package HRMS.app.services;

import HRMS.app.data.models.LeaveRequest;
import HRMS.app.data.Enum.LeaveStatus;
import HRMS.app.dtos.request.CreateLeaveRequestRequest;
import HRMS.app.dtos.request.UpdateLeaveRequestRequest;
import HRMS.app.dtos.response.LeaveRequestResponse;
import HRMS.app.exceptions.LeaveRequestNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.LeaveRequestRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDate;

@Service
@Transactional
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestRepository repository;
    private final EmployeeLeaveStatusService employeeLeaveStatusService;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public LeaveRequestServiceImpl(
            LeaveRequestRepository repository,
            EmployeeLeaveStatusService employeeLeaveStatusService,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.employeeLeaveStatusService = employeeLeaveStatusService;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage') or (hasAuthority('leave:apply') and @employeeAccess.isCurrentEmployee(#request.employeeId()))")
    public LeaveRequestResponse create(CreateLeaveRequestRequest request) {
        if (request.startDate() == null || request.endDate() == null ||
                request.endDate().isBefore(request.startDate())) {
            throw new InvalidRequestException("Leave end date must be on or after the start date");
        }
        LeaveRequest leaveRequest = requestMapper.map(request, LeaveRequest.class);
        leaveRequest.setStatus(LeaveStatus.PENDING);
        return toResponse(repository.save(leaveRequest));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveRequestResponse getById(Long id) {
        return toResponse(findLeaveRequest(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public List<LeaveRequestResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveRequestResponse update(Long id, UpdateLeaveRequestRequest request) {
        LeaveRequest leaveRequest = findLeaveRequest(id);
        requestMapper.map(request, leaveRequest);
        return toResponse(repository.save(leaveRequest));
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public void delete(Long id) {
        repository.delete(findLeaveRequest(id));
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage') or (hasAuthority('leave:approve:reports') and @employeeAccess.managesLeaveRequest(#id))")
    public LeaveRequestResponse updateStatus(Long id, LeaveStatus status) {
        LeaveRequest leaveRequest = findLeaveRequest(id);
        if (!leaveRequest.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid leave status transition from " +
                    leaveRequest.getStatus() + " to " + status);
        }
        leaveRequest.setStatus(status);
        LeaveRequestResponse response = toResponse(repository.save(leaveRequest));
        employeeLeaveStatusService.refreshEmployeeLeaveStatus(leaveRequest.getEmployeeId(), LocalDate.now());
        return response;
    }

    private LeaveRequest findLeaveRequest(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LeaveRequestNotFoundException("LeaveRequest not found: " + id));
    }

    private LeaveRequestResponse toResponse(LeaveRequest leaveRequest) {
        return responseMapper.map(leaveRequest, LeaveRequestResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public List<LeaveRequestResponse> getAllByStatus(LeaveStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
