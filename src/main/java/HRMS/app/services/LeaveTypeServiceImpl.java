package HRMS.app.services;

import HRMS.app.data.models.LeaveType;
import HRMS.app.dtos.request.CreateLeaveTypeRequest;
import HRMS.app.dtos.request.UpdateLeaveTypeRequest;
import HRMS.app.dtos.response.LeaveTypeResponse;
import HRMS.app.exceptions.LeaveTypeNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.LeaveTypeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LeaveTypeServiceImpl implements LeaveTypeService {
    private final LeaveTypeRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public LeaveTypeServiceImpl(
            LeaveTypeRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveTypeResponse create(CreateLeaveTypeRequest request) {
        LeaveType leaveType = requestMapper.map(request, LeaveType.class);
        return toResponse(repository.save(leaveType));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveTypeResponse getById(Long id) {
        return toResponse(findLeaveType(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public List<LeaveTypeResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveTypeResponse update(Long id, UpdateLeaveTypeRequest request) {
        LeaveType leaveType = findLeaveType(id);
        requestMapper.map(request, leaveType);
        return toResponse(repository.save(leaveType));
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public void delete(Long id) { repository.delete(findLeaveType(id)); }

    private LeaveType findLeaveType(Long id) {
        return repository.findById(id).orElseThrow(() -> new LeaveTypeNotFoundException("LeaveType not found: " + id));
    }

    private LeaveTypeResponse toResponse(LeaveType leaveType) {
        return responseMapper.map(leaveType, LeaveTypeResponse.class);
    }
}
