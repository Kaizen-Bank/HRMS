package HRMS.app.services;

import HRMS.app.repository.LoanRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.data.Enum.LoanStatus;
import HRMS.app.data.models.Loan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository repository;

    private LoanServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new LoanServiceImpl(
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

        assertThrows(HRMS.app.exceptions.LoanNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void financeCanApproveRequestedLoan() {
        Loan loan = new Loan();
        loan.setId(10L);
        loan.setStatus(LoanStatus.REQUESTED);
        when(repository.findById(10L)).thenReturn(Optional.of(loan));
        when(repository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.approve(10L);

        assertEquals(LoanStatus.APPROVED, response.status());
        verify(repository).save(loan);
    }

    @Test
    void financeCanRejectRequestedLoan() {
        Loan loan = new Loan();
        loan.setId(10L);
        loan.setStatus(LoanStatus.REQUESTED);
        when(repository.findById(10L)).thenReturn(Optional.of(loan));
        when(repository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.reject(10L);

        assertEquals(LoanStatus.REJECTED, response.status());
        verify(repository).save(loan);
    }

    @Test
    void approvedLoanCanBeActivatedAndCleared() {
        Loan loan = new Loan();
        loan.setId(10L);
        loan.setStatus(LoanStatus.APPROVED);
        when(repository.findById(10L)).thenReturn(Optional.of(loan));
        when(repository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var active = service.activate(10L);
        assertEquals(LoanStatus.ACTIVE, active.status());

        var cleared = service.clear(10L);
        assertEquals(LoanStatus.CLEARED, cleared.status());
    }
}
