package HRMS.app.services;

import HRMS.app.data.models.Permission;
import HRMS.app.dtos.request.CreatePermissionRequest;
import HRMS.app.dtos.request.UpdatePermissionRequest;
import HRMS.app.dtos.response.PermissionResponse;
import HRMS.app.exceptions.PermissionNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.PermissionRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public PermissionServiceImpl(
            PermissionRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public PermissionResponse create(CreatePermissionRequest request) {
        Permission permission = requestMapper.map(request, Permission.class);
        return toResponse(repository.save(permission));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public PermissionResponse getById(Long id) {
        return toResponse(findPermission(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public List<PermissionResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public PermissionResponse update(Long id, UpdatePermissionRequest request) {
        Permission permission = findPermission(id);
        requestMapper.map(request, permission);
        return toResponse(repository.save(permission));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public void delete(Long id) {
        repository.delete(findPermission(id));
    }

    private Permission findPermission(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PermissionNotFoundException("Permission not found: " + id));
    }

    private PermissionResponse toResponse(Permission permission) {
        return responseMapper.map(permission, PermissionResponse.class);
    }
}
