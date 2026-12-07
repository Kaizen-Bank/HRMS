package HRMS.app.services;

import HRMS.app.data.models.PayslipLine;
import HRMS.app.dtos.request.PayslipLineRequest;
import HRMS.app.dtos.request.PayslipLineRequest;
import HRMS.app.dtos.response.PayslipLineResponse;
import HRMS.app.exceptions.PayslipLineNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.PayslipLineRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;

@Service
@Transactional
public class PayslipLineServiceImpl implements PayslipLineService {

    private final PayslipLineRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public PayslipLineServiceImpl(
            PayslipLineRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayslipLineResponse create(PayslipLineRequest request) {
        PayslipLine payslipLine = requestMapper.map(request, PayslipLine.class);
        payslipLine.setLineType(request.lineType());
        return toResponse(repository.save(payslipLine));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public PayslipLineResponse getById(Long id) {
        return toResponse(findPayslipLine(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('payroll:read')")
    public List<PayslipLineResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public PayslipLineResponse update(Long id, PayslipLineRequest request) {
        PayslipLine payslipLine = findPayslipLine(id);
        requestMapper.map(request, payslipLine);
        payslipLine.setLineType(request.lineType());
        return toResponse(repository.save(payslipLine));
    }

    @Override
    @PreAuthorize("hasAuthority('payroll:run')")
    public void delete(Long id) {
        repository.delete(findPayslipLine(id));
    }

    @Override
    @PreAuthorize("hasAnyAuthority('payroll:run','payroll:read')")
    public BigDecimal calculateNetAmount(List<PayslipLineRequest> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new InvalidRequestException("At least one payslip line is required");
        }
        return lines.stream()
                .map(line -> {
                    if (line.lineType() == null || line.amount() == null) {
                        throw new InvalidRequestException("Each payslip line requires a type and amount");
                    }
                    return line.lineType().signedAmount(line.amount());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PayslipLine findPayslipLine(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PayslipLineNotFoundException("PayslipLine not found: " + id));
    }

    private PayslipLineResponse toResponse(PayslipLine payslipLine) {
        return responseMapper.map(payslipLine, PayslipLineResponse.class);
    }
}
