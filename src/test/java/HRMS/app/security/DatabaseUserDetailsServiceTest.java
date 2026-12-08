package HRMS.app.security;

import HRMS.app.data.models.Permission;
import HRMS.app.data.models.Role;
import HRMS.app.data.models.User;
import HRMS.app.data.models.Employee;
import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.UserRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class DatabaseUserDetailsServiceTest {

    @Mock UserRepository userRepository;
    @Mock EmployeeRepository employeeRepository;
    private DatabaseUserDetailsService userDetailsService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        userDetailsService = new DatabaseUserDetailsService(userRepository, employeeRepository);
    }

    @Test
    void loadsRoleAndPermissionAuthoritiesForEnabledUser() {
        Permission permission = new Permission();
        permission.setCode("leave:apply");

        Role role = new Role();
        role.setName("EMPLOYEE");
        role.setPermissions(Set.of(permission));

        User user = new User();
        user.setUsername("jane");
        user.setPasswordHash("encoded-password");
        user.setEnabled(true);
        user.setRoles(Set.of(role));
        when(userRepository.findByUsername("jane")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("jane");

        assertEquals("jane", details.getUsername());
        assertEquals("encoded-password", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE")));
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("leave:apply")));
    }

    @Test
    void disabledUserCannotAuthenticate() {
        User user = new User();
        user.setUsername("disabled");
        user.setPasswordHash("encoded-password");
        user.setEnabled(false);
        when(userRepository.findByUsername("disabled")).thenReturn(Optional.of(user));

        assertFalse(userDetailsService.loadUserByUsername("disabled").isEnabled());
    }

    @Test
    void missingUserRaisesUsernameNotFoundException() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing"));
    }

    @ParameterizedTest
    @EnumSource(EmployeeStatus.class)
    void should_apply_employment_status_to_authentication_when_employee_status_is_checked(EmployeeStatus status) {
        User user = new User();
        user.setUsername("staff");
        user.setPasswordHash("encoded");
        user.setEnabled(true);
        user.setEmployeeId(25L);
        when(userRepository.findByUsername("staff")).thenReturn(Optional.of(user));
        Employee employee = new Employee();
        employee.setStatus(status);
        when(employeeRepository.findById(25L)).thenReturn(Optional.of(employee));

        boolean enabled = userDetailsService.loadUserByUsername("staff").isEnabled();

        assertThat(enabled).isEqualTo(status == EmployeeStatus.ACTIVE || status == EmployeeStatus.ON_LEAVE);
    }

    @Test
    void should_deny_employee_login_when_employee_record_is_missing() {
        User user = new User();
        user.setUsername("orphan");
        user.setPasswordHash("encoded");
        user.setEnabled(true);
        user.setEmployeeId(25L);
        when(userRepository.findByUsername("orphan")).thenReturn(Optional.of(user));
        when(employeeRepository.findById(25L)).thenReturn(Optional.empty());

        assertThat(userDetailsService.loadUserByUsername("orphan").isEnabled()).isFalse();
    }
}
