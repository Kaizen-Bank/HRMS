package HRMS.app.services;

import HRMS.app.data.models.Payslip;
import HRMS.app.dtos.request.PayslipRequest;
import HRMS.app.dtos.request.PayslipRequest;
import HRMS.app.dtos.response.PayslipResponse;
import HRMS.app.exceptions.PayslipNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.PayslipRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PayslipServiceImpl implements PayslipService {

    private final PayslipRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public PayslipServiceImpl(
            PayslipRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayslipResponse create(PayslipRequest request) {
        Payslip payslip = requestMapper.map(request, Payslip.class);
        return toResponse(repository.save(payslip));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public PayslipResponse getById(Long id) {
        return toResponse(findPayslip(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<PayslipResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayslipResponse update(Long id, PayslipRequest request) {
        Payslip payslip = findPayslip(id);
        requestMapper.map(request, payslip);
        return toResponse(repository.save(payslip));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public void delete(Long id) {
        repository.delete(findPayslip(id));
    }

    private Payslip findPayslip(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PayslipNotFoundException("Payslip not found: " + id));
    }

    private PayslipResponse toResponse(Payslip payslip) {
        return responseMapper.map(payslip, PayslipResponse.class);
    }
}
