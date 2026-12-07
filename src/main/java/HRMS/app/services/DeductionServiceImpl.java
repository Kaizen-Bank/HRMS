package HRMS.app.services;

import HRMS.app.data.models.Deduction;
import HRMS.app.dtos.request.CreateDeductionRequest;
import HRMS.app.dtos.request.UpdateDeductionRequest;
import HRMS.app.dtos.response.DeductionResponse;
import HRMS.app.exceptions.DeductionNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.DeductionRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;

@Service
@Transactional
public class DeductionServiceImpl implements DeductionService {

    private final DeductionRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public DeductionServiceImpl(
            DeductionRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public DeductionResponse create(CreateDeductionRequest request) {
        Deduction deduction = requestMapper.map(request, Deduction.class);
        deduction.setCalcType(request.calcType());
        return toResponse(repository.save(deduction));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public DeductionResponse getById(Long id) {
        return toResponse(findDeduction(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<DeductionResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public DeductionResponse update(Long id, UpdateDeductionRequest request) {
        Deduction deduction = findDeduction(id);
        requestMapper.map(request, deduction);
        deduction.setCalcType(request.calcType());
        return toResponse(repository.save(deduction));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public void delete(Long id) {
        repository.delete(findDeduction(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public BigDecimal calculateAmount(Long deductionId, BigDecimal baseAmount) {
        Deduction deduction = findDeduction(deductionId);
        return deduction.getCalcType().calculate(deduction.getAmount(), baseAmount);
    }

    private Deduction findDeduction(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DeductionNotFoundException("Deduction not found: " + id));
    }

    private DeductionResponse toResponse(Deduction deduction) {
        return responseMapper.map(deduction, DeductionResponse.class);
    }
}
