package HRMS.app.services;

import HRMS.app.data.models.ApprovalWorkflow;
import HRMS.app.dtos.request.CreateApprovalWorkflowRequest;
import HRMS.app.dtos.request.UpdateApprovalWorkflowRequest;
import HRMS.app.dtos.response.ApprovalWorkflowResponse;
import HRMS.app.exceptions.ApprovalWorkflowNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.ApprovalWorkflowRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ApprovalWorkflowServiceImpl implements ApprovalWorkflowService {

    private final ApprovalWorkflowRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public ApprovalWorkflowServiceImpl(
            ApprovalWorkflowRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public ApprovalWorkflowResponse create(CreateApprovalWorkflowRequest request) {
        ApprovalWorkflow approvalWorkflow = requestMapper.map(request, ApprovalWorkflow.class);
        return toResponse(repository.save(approvalWorkflow));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public ApprovalWorkflowResponse getById(Long id) {
        return toResponse(findApprovalWorkflow(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public List<ApprovalWorkflowResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public ApprovalWorkflowResponse update(Long id, UpdateApprovalWorkflowRequest request) {
        ApprovalWorkflow approvalWorkflow = findApprovalWorkflow(id);
        requestMapper.map(request, approvalWorkflow);
        return toResponse(repository.save(approvalWorkflow));
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public void delete(Long id) {
        repository.delete(findApprovalWorkflow(id));
    }

    private ApprovalWorkflow findApprovalWorkflow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApprovalWorkflowNotFoundException("ApprovalWorkflow not found: " + id));
    }

    private ApprovalWorkflowResponse toResponse(ApprovalWorkflow approvalWorkflow) {
        return responseMapper.map(approvalWorkflow, ApprovalWorkflowResponse.class);
    }
}
