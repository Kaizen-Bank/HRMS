package HRMS.app.services;

import HRMS.app.repository.LeaveRequestRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.services.EmployeeLeaveStatusService;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.data.Enum.LeaveStatus;
import HRMS.app.data.models.LeaveRequest;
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
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository repository;

    @Mock
    private EmployeeLeaveStatusService employeeLeaveStatusService;

    private LeaveRequestServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new LeaveRequestServiceImpl(
                repository,
                employeeLeaveStatusService,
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

        assertThrows(HRMS.app.exceptions.LeaveRequestNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void approvedLeaveCannotBeCancelledOrChangedAgain() {
        LeaveRequest request = new LeaveRequest();
        request.setStatus(LeaveStatus.APPROVED);
        when(repository.findById(12L)).thenReturn(Optional.of(request));
        assertThrows(HRMS.app.exceptions.InvalidRequestException.class, () -> service.updateStatus(12L, LeaveStatus.CANCELLED));
        verify(repository, never()).save(any(LeaveRequest.class));
    }
}
