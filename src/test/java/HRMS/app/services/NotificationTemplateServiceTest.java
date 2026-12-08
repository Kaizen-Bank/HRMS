package HRMS.app.services;

import HRMS.app.repository.NotificationTemplateRepository;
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
class NotificationTemplateServiceTest {

    @Mock
    private NotificationTemplateRepository repository;

    private NotificationTemplateServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new NotificationTemplateServiceImpl(
                repository,
                config.employeeRequestMapper(),
                config.employeeResponseMapper()
        );
    }

    @Test
    void getAllReturnsAnEmptyListWhenRepositoryHasNoRecords() {
        when(repository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.getAll().isEmpty());

        verify(repository).findAll();
    }

    @Test
    void getByIdThrowsWhenRecordDoesNotExist() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HRMS.app.exceptions.NotificationTemplateNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }
}
