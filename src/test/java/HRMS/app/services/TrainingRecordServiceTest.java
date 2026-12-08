package HRMS.app.services;

import HRMS.app.repository.TrainingRecordRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.TrainingRecordStatus;
import HRMS.app.data.models.TrainingRecord;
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
class TrainingRecordServiceTest {

    @Mock
    private TrainingRecordRepository repository;

    private TrainingRecordServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new TrainingRecordServiceImpl(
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

        assertThrows(HRMS.app.exceptions.TrainingRecordNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void completedTrainingCannotBeReopened() {
        TrainingRecord record = new TrainingRecord();
        record.setStatus(TrainingRecordStatus.COMPLETED);
        when(repository.findById(12L)).thenReturn(Optional.of(record));
        assertThrows(HRMS.app.exceptions.InvalidRequestException.class, () -> service.changeStatus(12L, TrainingRecordStatus.IN_PROGRESS));
        verify(repository, never()).save(any(TrainingRecord.class));
    }
}
