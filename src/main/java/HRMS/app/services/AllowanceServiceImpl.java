package HRMS.app.services;

import HRMS.app.data.models.Allowance;
import HRMS.app.dtos.request.CreateAllowanceRequest;
import HRMS.app.dtos.request.UpdateAllowanceRequest;
import HRMS.app.dtos.response.AllowanceResponse;
import HRMS.app.exceptions.AllowanceNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.AllowanceRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;

@Service
@Transactional
public class AllowanceServiceImpl implements AllowanceService {

    private final AllowanceRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public AllowanceServiceImpl(
            AllowanceRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public AllowanceResponse create(CreateAllowanceRequest request) {
        Allowance allowance = requestMapper.map(request, Allowance.class);
        allowance.setCalcType(request.calcType());
        return toResponse(repository.save(allowance));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public AllowanceResponse getById(Long id) {
        return toResponse(findAllowance(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<AllowanceResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public AllowanceResponse update(Long id, UpdateAllowanceRequest request) {
        Allowance allowance = findAllowance(id);
        requestMapper.map(request, allowance);
        allowance.setCalcType(request.calcType());
        return toResponse(repository.save(allowance));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:adjust')")
    public void delete(Long id) {
        repository.delete(findAllowance(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public BigDecimal calculateAmount(Long allowanceId, BigDecimal baseAmount) {
        Allowance allowance = findAllowance(allowanceId);
        return allowance.getCalcType().calculate(allowance.getAmount(), baseAmount);
    }

    private Allowance findAllowance(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AllowanceNotFoundException("Allowance not found: " + id));
    }

    private AllowanceResponse toResponse(Allowance allowance) {
        return responseMapper.map(allowance, AllowanceResponse.class);
    }
}
