package HRMS.app.services;

import HRMS.app.repository.PayrollRunRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.PayrollStatus;
import HRMS.app.data.models.PayrollRun;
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
class PayrollRunServiceTest {

    @Mock
    private PayrollRunRepository repository;

    private PayrollRunServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new PayrollRunServiceImpl(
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

        assertThrows(HRMS.app.exceptions.ResourceNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void submitForApprovalMovesDraftRunToPendingApproval() {
        PayrollRun run = new PayrollRun();
        run.setId(10L);
        run.setStatus(PayrollStatus.DRAFT);
        when(repository.findById(10L)).thenReturn(Optional.of(run));
        when(repository.save(any(PayrollRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.submitForApproval(10L);

        assertEquals(PayrollStatus.PENDING_APPROVAL, response.status());
        verify(repository).save(run);
    }

    @Test
    void financeApprovalMovesPendingRunToApproved() {
        PayrollRun run = new PayrollRun();
        run.setId(10L);
        run.setStatus(PayrollStatus.PENDING_APPROVAL);
        when(repository.findById(10L)).thenReturn(Optional.of(run));
        when(repository.save(any(PayrollRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.approve(10L);

        assertEquals(PayrollStatus.APPROVED, response.status());
        verify(repository).save(run);
    }

    @Test
    void cannotApprovePayrollBeforeItIsSubmitted() {
        PayrollRun run = new PayrollRun();
        run.setId(10L);
        run.setStatus(PayrollStatus.DRAFT);
        when(repository.findById(10L)).thenReturn(Optional.of(run));

        assertThrows(HRMS.app.exceptions.InvalidRequestException.class, () -> service.approve(10L));
    }

    @Test
    void lockApprovedPayrollRun() {
        PayrollRun run = new PayrollRun();
        run.setId(10L);
        run.setStatus(PayrollStatus.APPROVED);
        when(repository.findById(10L)).thenReturn(Optional.of(run));
        when(repository.save(any(PayrollRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.lock(10L);

        assertEquals(PayrollStatus.LOCKED, response.status());
    }

    @Test
    void reverseLockedPayrollRun() {
        PayrollRun run = new PayrollRun();
        run.setId(10L);
        run.setStatus(PayrollStatus.LOCKED);
        when(repository.findById(10L)).thenReturn(Optional.of(run));
        when(repository.save(any(PayrollRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.reverse(10L);

        assertEquals(PayrollStatus.REVERSED, response.status());
    }
}
