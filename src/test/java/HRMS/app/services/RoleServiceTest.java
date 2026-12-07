package HRMS.app.services;

import HRMS.app.repository.RoleRepository;
import HRMS.app.repository.PermissionRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    private RoleServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new RoleServiceImpl(
                roleRepository,
                permissionRepository,
                config.employeeRequestMapper()
        );
    }

    @Test
    void getAllReturnsAnEmptyListWhenRepositoryHasNoRecords() {
        when(roleRepository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.getAll().isEmpty());

        verify(roleRepository).findAll();
    }

    @Test
    void getByIdThrowsWhenRecordDoesNotExist() {
        when(roleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(999L));

        verify(roleRepository).findById(999L);
    }
}
