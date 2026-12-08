package HRMS.app.services;

import HRMS.app.repository.DisciplinaryCaseRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.DisciplinaryCaseStatus;
import HRMS.app.data.models.DisciplinaryCase;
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
class DisciplinaryCaseServiceTest {

    @Mock
    private DisciplinaryCaseRepository caseRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private DisciplinaryCaseServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new DisciplinaryCaseServiceImpl(
                caseRepository,
                employeeRepository,
                config.employeeRequestMapper(),
                config.employeeResponseMapper()
        );
    }

    @Test
    void getAllReturnsAnEmptyListWhenRepositoryHasNoRecords() {
        when(caseRepository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.getAll().isEmpty());

        verify(caseRepository).findAll();
    }

    @Test
    void getByIdThrowsWhenRecordDoesNotExist() {
        when(caseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HRMS.app.exceptions.ResourceNotFoundException.class, () -> service.getById(999L));

        verify(caseRepository).findById(999L);
    }

    @Test
    void closedCaseCannotBeReopened() {
        DisciplinaryCase record = new DisciplinaryCase();
        record.setStatus(DisciplinaryCaseStatus.CLOSED);
        when(caseRepository.findById(12L)).thenReturn(Optional.of(record));
        assertThrows(HRMS.app.exceptions.InvalidRequestException.class, () -> service.changeStatus(12L, DisciplinaryCaseStatus.OPEN));
        verify(caseRepository, never()).save(any(DisciplinaryCase.class));
    }
}
