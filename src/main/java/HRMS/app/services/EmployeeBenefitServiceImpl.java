package HRMS.app.services;

import HRMS.app.data.models.EmployeeBenefit;
import HRMS.app.data.Enum.EmployeeBenefitStatus;
import HRMS.app.dtos.request.EmployeeBenefitRequest;
import HRMS.app.dtos.request.EmployeeBenefitRequest;
import HRMS.app.dtos.response.EmployeeBenefitResponse;
import HRMS.app.exceptions.EmployeeBenefitNotFoundException;
import HRMS.app.exceptions.InvalidBenefitStatusException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.EmployeeBenefitRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeBenefitServiceImpl implements EmployeeBenefitService {

    private final EmployeeBenefitRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public EmployeeBenefitServiceImpl(
            EmployeeBenefitRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public EmployeeBenefitResponse create(EmployeeBenefitRequest request) {
        EmployeeBenefit employeeBenefit = requestMapper.map(request, EmployeeBenefit.class);
        employeeBenefit.setStatus(EmployeeBenefitStatus.ACTIVE);
        return toResponse(repository.save(employeeBenefit));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('benefit:manage')")
    public EmployeeBenefitResponse getById(Long id) {
        return toResponse(findEmployeeBenefit(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('benefit:manage')")
    public List<EmployeeBenefitResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public EmployeeBenefitResponse update(Long id, EmployeeBenefitRequest request) {
        EmployeeBenefit employeeBenefit = findEmployeeBenefit(id);
        requestMapper.map(request, employeeBenefit);
        return toResponse(repository.save(employeeBenefit));
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public void delete(Long id) {
        repository.delete(findEmployeeBenefit(id));
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public EmployeeBenefitResponse changeStatus(Long id, EmployeeBenefitStatus status) {
        EmployeeBenefit benefit = findEmployeeBenefit(id);
        if (!benefit.getStatus().canTransitionTo(status)) {
            throw new InvalidBenefitStatusException("Invalid benefit status transition from " +
                    benefit.getStatus() + " to " + status);
        }
        benefit.setStatus(status);
        return toResponse(repository.save(benefit));
    }

    private EmployeeBenefit findEmployeeBenefit(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeBenefitNotFoundException("EmployeeBenefit not found: " + id));
    }

    private EmployeeBenefitResponse toResponse(EmployeeBenefit employeeBenefit) {
        return responseMapper.map(employeeBenefit, EmployeeBenefitResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('benefit:manage')")
    public List<EmployeeBenefitResponse> getAllByStatus(EmployeeBenefitStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
