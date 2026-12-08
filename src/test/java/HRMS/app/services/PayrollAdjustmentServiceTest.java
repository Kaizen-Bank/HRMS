package HRMS.app.services;

import HRMS.app.repository.PayrollAdjustmentRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.data.models.PayrollAdjustment;
import HRMS.app.data.Enum.AdjustmentType;
import java.math.BigDecimal;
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
class PayrollAdjustmentServiceTest {

    @Mock
    private PayrollAdjustmentRepository repository;

    private PayrollAdjustmentServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new PayrollAdjustmentServiceImpl(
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

        assertThrows(HRMS.app.exceptions.PayrollAdjustmentNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void correctionReplacesTheCurrentCalculatedAmount() {
        PayrollAdjustment adjustment = new PayrollAdjustment();
        adjustment.setAdjustmentType(AdjustmentType.CORRECTION);
        adjustment.setAmount(new BigDecimal("1200"));
        when(repository.findById(10L)).thenReturn(Optional.of(adjustment));
        org.assertj.core.api.Assertions.assertThat(service.applyToAmount(10L, new BigDecimal("1000")))
                .isEqualByComparingTo("1200");
        verify(repository).findById(10L);
    }
}
