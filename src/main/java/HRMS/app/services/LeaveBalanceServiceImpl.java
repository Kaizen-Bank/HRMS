package HRMS.app.services;

import HRMS.app.data.models.LeaveBalance;
import HRMS.app.dtos.request.CreateLeaveBalanceRequest;
import HRMS.app.dtos.request.UpdateLeaveBalanceRequest;
import HRMS.app.dtos.response.LeaveBalanceResponse;
import HRMS.app.exceptions.LeaveBalanceNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.LeaveBalanceRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LeaveBalanceServiceImpl implements LeaveBalanceService {

    private final LeaveBalanceRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public LeaveBalanceServiceImpl(
            LeaveBalanceRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveBalanceResponse create(CreateLeaveBalanceRequest request) {
        LeaveBalance leaveBalance = requestMapper.map(request, LeaveBalance.class);
        return toResponse(repository.save(leaveBalance));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveBalanceResponse getById(Long id) {
        return toResponse(findLeaveBalance(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('leave:manage')")
    public List<LeaveBalanceResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public LeaveBalanceResponse update(Long id, UpdateLeaveBalanceRequest request) {
        LeaveBalance leaveBalance = findLeaveBalance(id);
        requestMapper.map(request, leaveBalance);
        return toResponse(repository.save(leaveBalance));
    }

    @Override
    @PreAuthorize("hasAuthority('leave:manage')")
    public void delete(Long id) {
        repository.delete(findLeaveBalance(id));
    }

    private LeaveBalance findLeaveBalance(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LeaveBalanceNotFoundException("LeaveBalance not found: " + id));
    }

    private LeaveBalanceResponse toResponse(LeaveBalance leaveBalance) {
        return responseMapper.map(leaveBalance, LeaveBalanceResponse.class);
    }
}
