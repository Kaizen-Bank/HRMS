package HRMS.app.services;

import HRMS.app.data.models.Appraisal;
import HRMS.app.data.Enum.AppraisalStatus;
import HRMS.app.dtos.request.CreateAppraisalRequest;
import HRMS.app.dtos.request.UpdateAppraisalRequest;
import HRMS.app.dtos.response.AppraisalResponse;
import HRMS.app.exceptions.AppraisalNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.AppraisalRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppraisalServiceImpl implements AppraisalService {

    private final AppraisalRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public AppraisalServiceImpl(
            AppraisalRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalResponse create(CreateAppraisalRequest request) {
        Appraisal appraisal = requestMapper.map(request, Appraisal.class);
        appraisal.setStatus(AppraisalStatus.DRAFT);
        return toResponse(repository.save(appraisal));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalResponse getById(Long id) {
        return toResponse(findAppraisal(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public List<AppraisalResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalResponse update(Long id, UpdateAppraisalRequest request) {
        Appraisal appraisal = findAppraisal(id);
        requestMapper.map(request, appraisal);
        return toResponse(repository.save(appraisal));
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public void delete(Long id) {
        repository.delete(findAppraisal(id));
    }

    @Override
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public AppraisalResponse changeStatus(Long id, AppraisalStatus status) {
        Appraisal appraisal = findAppraisal(id);
        if (!appraisal.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid appraisal status transition from " +
                    appraisal.getStatus() + " to " + status);
        }
        appraisal.setStatus(status);
        return toResponse(repository.save(appraisal));
    }

    private Appraisal findAppraisal(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AppraisalNotFoundException("Appraisal not found: " + id));
    }

    private AppraisalResponse toResponse(Appraisal appraisal) {
        return responseMapper.map(appraisal, AppraisalResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('appraisal:manage')")
    public List<AppraisalResponse> getAllByStatus(AppraisalStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
