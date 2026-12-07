package HRMS.app.services;

import HRMS.app.data.models.SalaryStructure;
import HRMS.app.dtos.request.CreateSalaryStructureRequest;
import HRMS.app.dtos.request.UpdateSalaryStructureRequest;
import HRMS.app.dtos.response.SalaryStructureResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.SalaryStructureNotFoundException;
import HRMS.app.repository.SalaryStructureRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SalaryStructureServiceImpl implements SalaryStructureService {

    private final SalaryStructureRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public SalaryStructureServiceImpl(
            SalaryStructureRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('salary:manage')")
    public SalaryStructureResponse create(CreateSalaryStructureRequest request) {
        SalaryStructure salaryStructure = requestMapper.map(request, SalaryStructure.class);
        return toResponse(repository.save(salaryStructure));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public SalaryStructureResponse getById(Long id) {
        return toResponse(findSalaryStructure(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<SalaryStructureResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('salary:manage')")
    public SalaryStructureResponse update(Long id, UpdateSalaryStructureRequest request) {
        SalaryStructure salaryStructure = findSalaryStructure(id);
        requestMapper.map(request, salaryStructure);
        return toResponse(repository.save(salaryStructure));
    }

    @Override
    @PreAuthorize("hasAuthority('salary:manage')")
    public void delete(Long id) {
        repository.delete(findSalaryStructure(id));
    }

    private SalaryStructure findSalaryStructure(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new SalaryStructureNotFoundException("SalaryStructure not found: " + id));
    }

    private SalaryStructureResponse toResponse(SalaryStructure salaryStructure) {
        return responseMapper.map(salaryStructure, SalaryStructureResponse.class);
    }
}
