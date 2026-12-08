package HRMS.app.services;

import HRMS.app.repository.MovementRecordRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.MovementType;
import HRMS.app.dtos.request.CreateMovementRecordRequest;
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
class MovementRecordServiceTest {

    @Mock
    private MovementRecordRepository repository;

    private MovementRecordServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new MovementRecordServiceImpl(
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

        assertThrows(HRMS.app.exceptions.MovementRecordNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void salaryChangeCannotChangePositionAndDoesNotSaveInvalidRequest() {
        var request = new CreateMovementRecordRequest(5L, MovementType.SALARY_CHANGE,
                java.time.LocalDate.now(), 1L, 2L);
        assertThrows(HRMS.app.exceptions.InvalidRequestException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }
}
