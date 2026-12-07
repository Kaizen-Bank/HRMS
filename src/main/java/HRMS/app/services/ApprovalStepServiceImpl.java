package HRMS.app.services;

import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.data.models.ApprovalStep;
import HRMS.app.dtos.request.ApprovalStepRequest;
import HRMS.app.dtos.request.ApprovalStepRequest;
import HRMS.app.dtos.response.ApprovalStepResponse;
import HRMS.app.exceptions.ApprovalStepNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.ApprovalStepRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ApprovalStepServiceImpl implements ApprovalStepService {

    private final ApprovalStepRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public ApprovalStepServiceImpl(
            ApprovalStepRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public ApprovalStepResponse create(ApprovalStepRequest request) {
        ApprovalStep approvalStep = requestMapper.map(request, ApprovalStep.class);
        approvalStep.setDecision(request.decision());
        return toResponse(repository.save(approvalStep));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public ApprovalStepResponse getById(Long id) {
        return toResponse(findApprovalStep(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public List<ApprovalStepResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public ApprovalStepResponse update(Long id, ApprovalStepRequest request) {
        ApprovalStep approvalStep = findApprovalStep(id);
        requestMapper.map(request, approvalStep);
        approvalStep.setDecision(request.decision());
        return toResponse(repository.save(approvalStep));
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public void delete(Long id) {
        repository.delete(findApprovalStep(id));
    }

    private ApprovalStep findApprovalStep(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApprovalStepNotFoundException("ApprovalStep not found: " + id));
    }

    private ApprovalStepResponse toResponse(ApprovalStep approvalStep) {
        return responseMapper.map(approvalStep, ApprovalStepResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public List<ApprovalStepResponse> getAllByDecision(ApprovalStatus value) {
        return repository.findAllByDecision(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
