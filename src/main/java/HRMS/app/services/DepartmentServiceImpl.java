package HRMS.app.services;

import HRMS.app.data.models.Department;
import HRMS.app.dtos.request.CreateDepartmentRequest;
import HRMS.app.dtos.request.UpdateDepartmentRequest;
import HRMS.app.dtos.response.DepartmentResponse;
import HRMS.app.exceptions.DepartmentNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.DepartmentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public DepartmentServiceImpl(
            DepartmentRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public DepartmentResponse create(CreateDepartmentRequest request) {
        Department department = requestMapper.map(request, Department.class);
        return toResponse(repository.save(department));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('organization:manage')")
    public DepartmentResponse getById(Long id) {
        return toResponse(findDepartment(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('organization:manage')")
    public List<DepartmentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public DepartmentResponse update(Long id, UpdateDepartmentRequest request) {
        Department department = findDepartment(id);
        requestMapper.map(request, department);
        return toResponse(repository.save(department));
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public void delete(Long id) {
        repository.delete(findDepartment(id));
    }

    private Department findDepartment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found: " + id));
    }

    private DepartmentResponse toResponse(Department department) {
        return responseMapper.map(department, DepartmentResponse.class);
    }
}
