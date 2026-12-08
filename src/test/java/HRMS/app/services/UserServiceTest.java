package HRMS.app.services;

import HRMS.app.config.ModelMapperConfig;
import HRMS.app.data.models.Role;
import HRMS.app.data.models.User;
import HRMS.app.dtos.request.AssignRolesRequest;
import HRMS.app.dtos.request.ChangePasswordRequest;
import HRMS.app.dtos.request.CreateUserRequest;
import HRMS.app.dtos.request.UpdateUserRequest;
import HRMS.app.exceptions.DuplicateResourceException;
import HRMS.app.exceptions.InvalidPasswordException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.UserNotFoundException;
import HRMS.app.exceptions.UsernameAlreadyInUseException;
import HRMS.app.repository.RoleRepository;
import HRMS.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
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
class UserServiceTest {
    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserServiceImpl service;

    @BeforeEach
    void configureMapper() {
        ReflectionTestUtils.setField(service, "requestMapper", new ModelMapperConfig().employeeRequestMapper());
    }

    @Test
    void should_create_enabled_user_with_encoded_password_when_username_is_available() {
        when(userRepository.existsByUsername("jane")).thenReturn(false);
        when(passwordEncoder.encode("secret-123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        var response = service.create(new CreateUserRequest("jane", "secret-123", 5L));

        assertThat(response.username()).isEqualTo("jane");
        assertThat(response.enabled()).isTrue();
        assertThat(response.toString()).doesNotContain("encoded", "secret-123");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("encoded");
        assertThat(captor.getValue().getEmployeeId()).isEqualTo(5L);
    }

    @Test
    void should_reject_duplicate_username_without_encoding_or_saving() {
        when(userRepository.existsByUsername("jane")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateUserRequest("jane", "secret-123", 5L)))
                .isInstanceOf(UsernameAlreadyInUseException.class)
                .hasMessage("Username is already in use: jane");

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void should_get_user_by_id_without_exposing_password_hash() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        var response = service.getById(2L);

        assertThat(response.username()).isEqualTo("jane");
        assertThat(response.toString()).doesNotContain("hashed");
    }

    @Test
    void should_throw_user_not_found_for_unknown_id() {
        when(userRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(404L)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void should_return_empty_user_list_when_no_users_exist() {
        when(userRepository.findAll()).thenReturn(List.of());

        assertThat(service.getAll()).isEmpty();
    }

    @Test
    void should_update_user_and_allow_own_username() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameAndIdNot("jane", 2L)).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        assertThat(service.update(2L, new UpdateUserRequest("jane", 9L)).username()).isEqualTo("jane");
        assertThat(user.getEmployeeId()).isEqualTo(9L);
        verify(userRepository).save(user);
    }

    @Test
    void should_reject_update_username_used_by_another_user() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, "jane", true)));
        when(userRepository.existsByUsernameAndIdNot("other", 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(2L, new UpdateUserRequest("other", 9L)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void should_delete_existing_user() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        service.delete(2L);

        verify(userRepository).delete(user);
    }

    @Test
    void should_change_password_after_verifying_current_password() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current-password", "hashed")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        when(userRepository.save(user)).thenReturn(user);

        service.changePassword(2L, new ChangePasswordRequest("current-password", "new-password"));

        assertThat(user.getPasswordHash()).isEqualTo("new-hash");
        verify(userRepository).save(user);
    }

    @Test
    void should_reject_wrong_current_password_without_saving() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(2L, new ChangePasswordRequest("wrong", "new-password")))
                .isInstanceOf(InvalidPasswordException.class);
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void should_replace_user_roles_when_all_role_ids_exist() {
        User user = user(2L, "jane", true);
        Role role = role(10L, "EMPLOYEE");
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(roleRepository.findAllById(Set.of(10L))).thenReturn(List.of(role));
        when(userRepository.save(user)).thenReturn(user);

        assertThat(service.assignRoles(2L, new AssignRolesRequest(Set.of(10L))).roles()).containsExactly("EMPLOYEE");
        assertThat(user.getRoles()).containsExactly(role);
    }

    @Test
    void should_reject_empty_or_missing_roles_without_saving() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.assignRoles(2L, new AssignRolesRequest(Set.of())))
                .isInstanceOf(HRMS.app.exceptions.InvalidRequestException.class);
        when(roleRepository.findAllById(Set.of(10L, 11L))).thenReturn(List.of(role(10L, "EMPLOYEE")));
        assertThatThrownBy(() -> service.assignRoles(2L, new AssignRolesRequest(Set.of(10L, 11L))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void should_enable_or_disable_user_when_flag_changes() {
        User user = user(2L, "jane", true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        assertThat(service.setEnabled(2L, false).enabled()).isFalse();
        assertThat(user.isEnabled()).isFalse();
        verify(userRepository).save(user);
    }

    private static User user(Long id, String username, boolean enabled) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPasswordHash("hashed");
        user.setEnabled(enabled);
        return user;
    }

    private static Role role(Long id, String name) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        return role;
    }
}
