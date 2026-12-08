package HRMS.app.services;

import HRMS.app.data.models.Role;
import HRMS.app.data.models.Permission;
import HRMS.app.dtos.request.AssignPermissionsRequest;
import HRMS.app.dtos.request.CreateRoleRequest;
import HRMS.app.dtos.request.UpdateRoleRequest;
import HRMS.app.dtos.response.RoleResponse;
import HRMS.app.exceptions.DuplicateResourceException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.RoleNotFoundException;
import HRMS.app.repository.RoleRepository;
import HRMS.app.repository.PermissionRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final ModelMapper requestMapper;

    public RoleServiceImpl(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper
    ) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.requestMapper = requestMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public RoleResponse create(CreateRoleRequest request) {
        if (roleRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Role name is already in use: " + request.name());
        }
        Role role = requestMapper.map(request, Role.class);
        return toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public RoleResponse getById(Long id) {
        return toResponse(findRole(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public List<RoleResponse> getAll() {
        return roleRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")

    public RoleResponse update(Long id, UpdateRoleRequest request) {
        Role role = findRole(id);
        if (roleRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("Role name is already in use: " + request.name());
        }
        requestMapper.map(request, role);
        return toResponse(roleRepository.save(role));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public void delete(Long id) {
        roleRepository.delete(findRole(id));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public RoleResponse assignPermissions(Long roleId, AssignPermissionsRequest request) {
        if (request == null || request.permissionIds() == null || request.permissionIds().isEmpty()
                || request.permissionIds().stream().anyMatch(Objects::isNull)) {
            throw new InvalidRequestException("At least one valid permission ID is required");
        }
        Role role = findRole(roleId);
        Set<Permission> permissions = permissionRepository.findAllById(request.permissionIds())
                .stream().collect(Collectors.toSet());
        if (permissions.size() != request.permissionIds().size()) {
            throw new ResourceNotFoundException("One or more permission IDs were not found");
        }
        role.setPermissions(permissions);
        return toResponse(roleRepository.save(role));
    }

    private Role findRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException("Role not found: " + id));
    }

    private RoleResponse toResponse(Role role) {
        List<String> permissions = role.getPermissions() == null
                ? List.of()
                : role.getPermissions().stream().map(Permission::getCode).sorted().toList();
        return new RoleResponse(role.getId(), role.getName(), role.getDescription(), permissions);
    }
}
