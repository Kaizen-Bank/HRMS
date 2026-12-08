package HRMS.app.services;

import HRMS.app.repository.ApplicationRepository;
import HRMS.app.repository.VacancyRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.ApplicationStatus;
import HRMS.app.data.models.Application;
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
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;


@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private VacancyRepository vacancyRepository;

    private ApplicationServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new ApplicationServiceImpl(
                applicationRepository,
                vacancyRepository,
                config.employeeRequestMapper(),
                config.employeeResponseMapper()
        );
    }

    @Test
    void getAllReturnsAnEmptyListWhenRepositoryHasNoRecords() {
        when(applicationRepository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.getAll().isEmpty());

        verify(applicationRepository).findAll();
    }

    @Test
    void getByIdThrowsWhenRecordDoesNotExist() {
        when(applicationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HRMS.app.exceptions.ApplicationNotFoundException.class, () -> service.getById(999L));

        verify(applicationRepository).findById(999L);
    }

    @Test
    void applicationCannotSkipFromSubmittedToInterviewed() {
        Application application = new Application();
        application.setStatus(ApplicationStatus.SUBMITTED);
        when(applicationRepository.findById(12L)).thenReturn(Optional.of(application));
        assertThrows(HRMS.app.exceptions.InvalidRequestException.class, () -> service.changeStatus(12L, ApplicationStatus.INTERVIEWED));
        verify(applicationRepository, never()).save(any(Application.class));
    }
}
