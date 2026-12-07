package HRMS.app.services;

import HRMS.app.data.Enum.AdjustmentType;
import HRMS.app.data.models.PayrollAdjustment;
import HRMS.app.dtos.request.CreatePayrollAdjustmentRequest;
import HRMS.app.dtos.request.UpdatePayrollAdjustmentRequest;
import HRMS.app.dtos.response.PayrollAdjustmentResponse;
import HRMS.app.exceptions.PayrollAdjustmentNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.PayrollAdjustmentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;

@Service
@Transactional
public class PayrollAdjustmentServiceImpl implements PayrollAdjustmentService {

    private final PayrollAdjustmentRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public PayrollAdjustmentServiceImpl(
            PayrollAdjustmentRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public PayrollAdjustmentResponse create(CreatePayrollAdjustmentRequest request) {
        PayrollAdjustment payrollAdjustment = requestMapper.map(request, PayrollAdjustment.class);
        payrollAdjustment.setAdjustmentType(request.adjustmentType());
        return toResponse(repository.save(payrollAdjustment));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public PayrollAdjustmentResponse getById(Long id) {
        return toResponse(findPayrollAdjustment(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<PayrollAdjustmentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public PayrollAdjustmentResponse update(Long id, UpdatePayrollAdjustmentRequest request) {
        PayrollAdjustment payrollAdjustment = findPayrollAdjustment(id);
        requestMapper.map(request, payrollAdjustment);
        payrollAdjustment.setAdjustmentType(request.adjustmentType());
        return toResponse(repository.save(payrollAdjustment));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public void delete(Long id) {
        repository.delete(findPayrollAdjustment(id));
    }

    private PayrollAdjustment findPayrollAdjustment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PayrollAdjustmentNotFoundException("PayrollAdjustment not found: " + id));
    }

    private PayrollAdjustmentResponse toResponse(PayrollAdjustment payrollAdjustment) {
        return responseMapper.map(payrollAdjustment, PayrollAdjustmentResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<PayrollAdjustmentResponse> getAllByAdjustmentType(AdjustmentType value) {
        return repository.findAllByAdjustmentType(value).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public BigDecimal applyToAmount(Long adjustmentId, BigDecimal currentAmount) {
        PayrollAdjustment adjustment = findPayrollAdjustment(adjustmentId);
        return adjustment.getAdjustmentType().apply(currentAmount, adjustment.getAmount());
    }
}
