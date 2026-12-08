package HRMS.app.services;

import HRMS.app.config.ModelMapperConfig;
import HRMS.app.data.models.Permission;
import HRMS.app.data.models.Role;
import HRMS.app.dtos.request.AssignPermissionsRequest;
import HRMS.app.dtos.request.CreateRoleRequest;
import HRMS.app.dtos.request.UpdateRoleRequest;
import HRMS.app.exceptions.DuplicateResourceException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.RoleNotFoundException;
import HRMS.app.repository.PermissionRepository;
import HRMS.app.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {
    @Mock RoleRepository roleRepository;
    @Mock PermissionRepository permissionRepository;
    @InjectMocks RoleServiceImpl service;

    @BeforeEach
    void configureMapper() {
        ReflectionTestUtils.setField(service, "requestMapper", new ModelMapperConfig().employeeRequestMapper());
    }

    @Test
    void should_create_role_when_name_is_available() {
        when(roleRepository.existsByName("HR_OFFICER")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> {
            Role role = invocation.getArgument(0);
            role.setId(1L);
            return role;
        });
        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);

        var response = service.create(new CreateRoleRequest("HR_OFFICER", "Human resources"));

        assertThat(response.name()).isEqualTo("HR_OFFICER");
        verify(roleRepository).save(captor.capture());
        assertThat(captor.getValue().getDescription()).isEqualTo("Human resources");
    }

    @Test
    void should_reject_duplicate_role_name_without_saving() {
        when(roleRepository.existsByName("HR_OFFICER")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateRoleRequest("HR_OFFICER", "Duplicate")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    void should_get_role_and_its_sorted_permission_codes() {
        Role role = role(2L, "EMPLOYEE");
        role.setPermissions(Set.of(permission(2L, "leave:apply"), permission(1L, "profile:read")));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));

        assertThat(service.getById(2L).permissions()).containsExactly("leave:apply", "profile:read");
    }

    @Test
    void should_throw_role_not_found_for_unknown_id() {
        when(roleRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(404L)).isInstanceOf(RoleNotFoundException.class);
    }

    @Test
    void should_return_empty_role_list_when_repository_is_empty() {
        when(roleRepository.findAll()).thenReturn(List.of());

        assertThat(service.getAll()).isEmpty();
    }

    @Test
    void should_update_role_when_retaining_its_own_unique_name() {
        Role role = role(2L, "EMPLOYEE");
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(roleRepository.existsByNameAndIdNot("EMPLOYEE", 2L)).thenReturn(false);
        when(roleRepository.save(role)).thenReturn(role);

        assertThat(service.update(2L, new UpdateRoleRequest("EMPLOYEE", "Updated" )).description())
                .isEqualTo("Updated");
        verify(roleRepository).save(role);
    }

    @Test
    void should_reject_update_when_another_role_uses_the_name() {
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role(2L, "EMPLOYEE")));
        when(roleRepository.existsByNameAndIdNot("ADMIN", 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(2L, new UpdateRoleRequest("ADMIN", "Admin")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    void should_delete_existing_role() {
        Role role = role(2L, "EMPLOYEE");
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));

        service.delete(2L);

        verify(roleRepository).delete(role);
    }

    @Test
    void should_assign_all_requested_permissions() {
        Role role = role(2L, "EMPLOYEE");
        Permission permission = permission(5L, "leave:apply");
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(permissionRepository.findAllById(Set.of(5L))).thenReturn(List.of(permission));
        when(roleRepository.save(role)).thenReturn(role);

        assertThat(service.assignPermissions(2L, new AssignPermissionsRequest(Set.of(5L))).permissions())
                .containsExactly("leave:apply");
    }

    @Test
    void should_reject_missing_permission_and_not_change_role() {
        Role role = role(2L, "EMPLOYEE");
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(permissionRepository.findAllById(Set.of(5L, 6L))).thenReturn(List.of(permission(5L, "leave:apply")));

        assertThatThrownBy(() -> service.assignPermissions(2L, new AssignPermissionsRequest(Set.of(5L, 6L))))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(role.getPermissions()).isEmpty();
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    void should_reject_null_or_empty_permission_set_without_repository_call() {
        assertThatThrownBy(() -> service.assignPermissions(2L, new AssignPermissionsRequest(null)))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> service.assignPermissions(2L, new AssignPermissionsRequest(Set.of())))
                .isInstanceOf(InvalidRequestException.class);
        verify(roleRepository, never()).findById(any());
        verify(permissionRepository, never()).findAllById(any());
    }

    private static Role role(Long id, String name) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        role.setDescription("Description");
        return role;
    }

    private static Permission permission(Long id, String code) {
        Permission permission = new Permission();
        permission.setId(id);
        permission.setCode(code);
        return permission;
    }
}
