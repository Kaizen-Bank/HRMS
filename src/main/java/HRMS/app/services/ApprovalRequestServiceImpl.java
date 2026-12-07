package HRMS.app.services;

import HRMS.app.data.models.ApprovalRequest;
import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.dtos.request.CreateApprovalRequestRequest;
import HRMS.app.dtos.request.UpdateApprovalRequestRequest;
import HRMS.app.dtos.response.ApprovalRequestResponse;
import HRMS.app.exceptions.ApprovalRequestNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.ApprovalRequestRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ApprovalRequestServiceImpl implements ApprovalRequestService {

    private final ApprovalRequestRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public ApprovalRequestServiceImpl(
            ApprovalRequestRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAnyAuthority('leave:approve:reports','payroll:approve','loan:approve','workflow:manage')")
    public ApprovalRequestResponse create(CreateApprovalRequestRequest request) {
        ApprovalRequest approvalRequest = requestMapper.map(request, ApprovalRequest.class);
        approvalRequest.setStatus(ApprovalStatus.PENDING);
        return toResponse(repository.save(approvalRequest));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyAuthority('leave:manage','payroll:approve','loan:approve','workflow:manage')")
    public ApprovalRequestResponse getById(Long id) {
        return toResponse(findApprovalRequest(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyAuthority('leave:manage','payroll:approve','loan:approve','workflow:manage')")
    public List<ApprovalRequestResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAnyAuthority('leave:approve:reports','payroll:approve','loan:approve','workflow:manage')")
    public ApprovalRequestResponse update(Long id, UpdateApprovalRequestRequest request) {
        ApprovalRequest approvalRequest = findApprovalRequest(id);
        requestMapper.map(request, approvalRequest);
        return toResponse(repository.save(approvalRequest));
    }

    @Override
    @PreAuthorize("hasAnyAuthority('leave:approve:reports','payroll:approve','loan:approve','workflow:manage')")
    public void delete(Long id) {
        repository.delete(findApprovalRequest(id));
    }

    @Override
    @PreAuthorize("hasAnyAuthority('leave:approve:reports','payroll:approve','loan:approve','workflow:manage')")
    public ApprovalRequestResponse changeStatus(Long id, ApprovalStatus status) {
        ApprovalRequest approvalRequest = findApprovalRequest(id);
        if (!approvalRequest.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid approval status transition from " +
                    approvalRequest.getStatus() + " to " + status);
        }
        approvalRequest.setStatus(status);
        return toResponse(repository.save(approvalRequest));
    }

    private ApprovalRequest findApprovalRequest(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApprovalRequestNotFoundException("ApprovalRequest not found: " + id));
    }

    private ApprovalRequestResponse toResponse(ApprovalRequest approvalRequest) {
        return responseMapper.map(approvalRequest, ApprovalRequestResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyAuthority('leave:manage','payroll:read','loan:read','workflow:manage')")
    public List<ApprovalRequestResponse> getAllByStatus(ApprovalStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
