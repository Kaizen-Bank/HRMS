package HRMS.app.services;

import HRMS.app.repository.EmployeeBenefitRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.EmployeeBenefitStatus;
import HRMS.app.data.models.EmployeeBenefit;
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
class EmployeeBenefitServiceTest {

    @Mock
    private EmployeeBenefitRepository repository;

    private EmployeeBenefitServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new EmployeeBenefitServiceImpl(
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

        assertThrows(HRMS.app.exceptions.EmployeeBenefitNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void endedBenefitCannotBeReactivated() {
        EmployeeBenefit benefit = new EmployeeBenefit();
        benefit.setStatus(EmployeeBenefitStatus.ENDED);
        when(repository.findById(12L)).thenReturn(Optional.of(benefit));
        assertThrows(HRMS.app.exceptions.InvalidBenefitStatusException.class, () -> service.changeStatus(12L, EmployeeBenefitStatus.ACTIVE));
        verify(repository, never()).save(any(EmployeeBenefit.class));
    }
}
