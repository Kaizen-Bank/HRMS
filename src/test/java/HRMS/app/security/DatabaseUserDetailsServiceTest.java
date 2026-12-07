package HRMS.app.security;

import HRMS.app.data.models.Permission;
import HRMS.app.data.models.Role;
import HRMS.app.data.models.User;
import HRMS.app.repository.UserRepository;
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

class DatabaseUserDetailsServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final DatabaseUserDetailsService userDetailsService = new DatabaseUserDetailsService(userRepository);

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
}
