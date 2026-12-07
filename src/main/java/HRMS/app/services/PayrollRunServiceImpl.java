package HRMS.app.services;

import HRMS.app.data.models.PayrollRun;
import HRMS.app.data.Enum.PayrollStatus;
import HRMS.app.dtos.request.CreatePayrollRunRequest;
import HRMS.app.dtos.request.UpdatePayrollRunRequest;
import HRMS.app.dtos.response.PayrollRunResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.PayrollRunRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PayrollRunServiceImpl implements PayrollRunService {

    private final PayrollRunRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public PayrollRunServiceImpl(
            PayrollRunRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayrollRunResponse create(CreatePayrollRunRequest request) {
        PayrollRun payrollRun = requestMapper.map(request, PayrollRun.class);
        payrollRun.setStatus(PayrollStatus.DRAFT);
        return toResponse(repository.save(payrollRun));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public PayrollRunResponse getById(Long id) {
        return toResponse(findPayrollRun(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<PayrollRunResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayrollRunResponse update(Long id, UpdatePayrollRunRequest request) {
        PayrollRun payrollRun = findPayrollRun(id);
        if (payrollRun.getStatus() == PayrollStatus.LOCKED || payrollRun.getStatus() == PayrollStatus.REVERSED) {
            throw new InvalidRequestException("A locked or reversed payroll run cannot be edited");
        }
        requestMapper.map(request, payrollRun);
        return toResponse(repository.save(payrollRun));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public void delete(Long id) {
        repository.delete(findPayrollRun(id));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayrollRunResponse submitForApproval(Long id) {
        PayrollRun payrollRun = findPayrollRun(id);
        if (!payrollRun.getStatus().canTransitionTo(PayrollStatus.PENDING_APPROVAL)) {
            throw new InvalidRequestException("Only a draft payroll run can be submitted for approval");
        }
        payrollRun.setStatus(PayrollStatus.PENDING_APPROVAL);
        return toResponse(repository.save(payrollRun));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:approve')")
    public PayrollRunResponse approve(Long id) {
        PayrollRun payrollRun = findPayrollRun(id);
        if (!payrollRun.getStatus().canTransitionTo(PayrollStatus.APPROVED)) {
            throw new InvalidRequestException("Only a pending payroll run can be approved");
        }
        payrollRun.setStatus(PayrollStatus.APPROVED);
        return toResponse(repository.save(payrollRun));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:approve')")
    public PayrollRunResponse lock(Long id) {
        PayrollRun payrollRun = findPayrollRun(id);
        if (!payrollRun.getStatus().canTransitionTo(PayrollStatus.LOCKED)) {
            throw new InvalidRequestException("Only an approved payroll run can be locked");
        }
        payrollRun.setStatus(PayrollStatus.LOCKED);
        return toResponse(repository.save(payrollRun));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:approve')")
    public PayrollRunResponse reverse(Long id) {
        PayrollRun payrollRun = findPayrollRun(id);
        if (!payrollRun.getStatus().canTransitionTo(PayrollStatus.REVERSED)) {
            throw new InvalidRequestException("Only an approved or locked payroll run can be reversed");
        }
        payrollRun.setStatus(PayrollStatus.REVERSED);
        return toResponse(repository.save(payrollRun));
    }

    private PayrollRun findPayrollRun(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PayrollRun not found: " + id));
    }

    private PayrollRunResponse toResponse(PayrollRun payrollRun) {
        return responseMapper.map(payrollRun, PayrollRunResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<PayrollRunResponse> getAllByStatus(PayrollStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
