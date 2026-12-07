package HRMS.app.services;

import HRMS.app.data.models.WorkflowStep;
import HRMS.app.dtos.request.WorkflowStepRequest;
import HRMS.app.dtos.request.WorkflowStepRequest;
import HRMS.app.dtos.response.WorkflowStepResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.WorkflowStepNotFoundException;
import HRMS.app.repository.WorkflowStepRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WorkflowStepServiceImpl implements WorkflowStepService {

    private final WorkflowStepRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public WorkflowStepServiceImpl(
            WorkflowStepRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public WorkflowStepResponse create(WorkflowStepRequest request) {
        WorkflowStep workflowStep = requestMapper.map(request, WorkflowStep.class);
        return toResponse(repository.save(workflowStep));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public WorkflowStepResponse getById(Long id) {
        return toResponse(findWorkflowStep(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('workflow:manage')")
    public List<WorkflowStepResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public WorkflowStepResponse update(Long id, WorkflowStepRequest request) {
        WorkflowStep workflowStep = findWorkflowStep(id);
        requestMapper.map(request, workflowStep);
        return toResponse(repository.save(workflowStep));
    }

    @Override
    @PreAuthorize("hasAuthority('workflow:manage')")
    public void delete(Long id) {
        repository.delete(findWorkflowStep(id));
    }

    private WorkflowStep findWorkflowStep(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new WorkflowStepNotFoundException("WorkflowStep not found: " + id));
    }

    private WorkflowStepResponse toResponse(WorkflowStep workflowStep) {
        return responseMapper.map(workflowStep, WorkflowStepResponse.class);
    }
}
