package HRMS.app.services;

import HRMS.app.config.ModelMapperConfig;
import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.data.models.ApprovalStep;
import HRMS.app.dtos.request.ApprovalStepRequest;
import HRMS.app.dtos.response.ApprovalStepResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.ApprovalStepRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApprovalStepServiceTest {

    @Mock
    private ApprovalStepRepository approvalStepRepository;

    private ApprovalStepServiceImpl approvalStepService;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        ModelMapper requestMapper = config.employeeRequestMapper();
        ModelMapper responseMapper = config.employeeResponseMapper();
        approvalStepService = new ApprovalStepServiceImpl(
                approvalStepRepository, requestMapper, responseMapper);
    }

    @Test
    void createMapsAndSavesApprovalStep() {
        ApprovalStepRequest request = request(ApprovalStatus.APPROVED);
        when(approvalStepRepository.save(any(ApprovalStep.class))).thenAnswer(invocation -> {
            ApprovalStep step = invocation.getArgument(0);
            step.setId(15L);
            return step;
        });

        ApprovalStepResponse response = approvalStepService.create(request);

        assertEquals(15L, response.id());
        assertEquals(2, response.stepOrder());
        assertEquals(40L, response.approvalId());
        assertEquals(ApprovalStatus.APPROVED, response.decision());
        assertEquals(request.decidedAt(), response.decidedAt());
        verify(approvalStepRepository).save(any(ApprovalStep.class));
    }

    @Test
    void updateMapsRequestOntoExistingStep() {
        ApprovalStep existing = new ApprovalStep();
        existing.setId(15L);
        when(approvalStepRepository.findById(15L)).thenReturn(Optional.of(existing));
        when(approvalStepRepository.save(any(ApprovalStep.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApprovalStepResponse response = approvalStepService.update(15L, request(ApprovalStatus.REJECTED));

        assertEquals(15L, response.id());
        assertEquals(ApprovalStatus.REJECTED, response.decision());
        verify(approvalStepRepository).save(existing);
    }

    @Test
    void getByIdThrowsWhenStepDoesNotExist() {
        when(approvalStepRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(HRMS.app.exceptions.ApprovalStepNotFoundException.class, () -> approvalStepService.getById(99L));
        verify(approvalStepRepository, never()).save(any(ApprovalStep.class));
    }

    private static ApprovalStepRequest request(ApprovalStatus decision) {
        return new ApprovalStepRequest(2, 40L, decision, LocalDateTime.of(2026, 12, 7, 9, 30));
    }
}
