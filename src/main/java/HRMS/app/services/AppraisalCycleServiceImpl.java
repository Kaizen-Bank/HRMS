package HRMS.app.services;

import HRMS.app.data.models.AppraisalCycle;
import HRMS.app.dtos.request.CreateAppraisalCycleRequest;
import HRMS.app.dtos.request.UpdateAppraisalCycleRequest;
import HRMS.app.dtos.response.AppraisalCycleResponse;
import HRMS.app.exceptions.AppraisalCycleNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.AppraisalCycleRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppraisalCycleServiceImpl implements AppraisalCycleService {

    private final AppraisalCycleRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public AppraisalCycleServiceImpl(
            AppraisalCycleRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalCycleResponse create(CreateAppraisalCycleRequest request) {
        AppraisalCycle appraisalCycle = requestMapper.map(request, AppraisalCycle.class);
        return toResponse(repository.save(appraisalCycle));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalCycleResponse getById(Long id) {
        return toResponse(findAppraisalCycle(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public List<AppraisalCycleResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalCycleResponse update(Long id, UpdateAppraisalCycleRequest request) {
        AppraisalCycle appraisalCycle = findAppraisalCycle(id);
        requestMapper.map(request, appraisalCycle);
        return toResponse(repository.save(appraisalCycle));
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public void delete(Long id) {
        repository.delete(findAppraisalCycle(id));
    }

    private AppraisalCycle findAppraisalCycle(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AppraisalCycleNotFoundException("AppraisalCycle not found: " + id));
    }

    private AppraisalCycleResponse toResponse(AppraisalCycle appraisalCycle) {
        return responseMapper.map(appraisalCycle, AppraisalCycleResponse.class);
    }
}
