package HRMS.app.services;

import HRMS.app.data.models.LoanRepayment;
import HRMS.app.dtos.request.LoanRepaymentRequest;
import HRMS.app.dtos.request.LoanRepaymentRequest;
import HRMS.app.dtos.response.LoanRepaymentResponse;
import HRMS.app.exceptions.LoanRepaymentNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.LoanRepaymentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LoanRepaymentServiceImpl implements LoanRepaymentService {

    private final LoanRepaymentRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public LoanRepaymentServiceImpl(
            LoanRepaymentRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanRepaymentResponse create(LoanRepaymentRequest request) {
        LoanRepayment loanRepayment = requestMapper.map(request, LoanRepayment.class);
        return toResponse(repository.save(loanRepayment));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('loan:read')")
    public LoanRepaymentResponse getById(Long id) {
        return toResponse(findLoanRepayment(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('loan:read')")
    public List<LoanRepaymentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanRepaymentResponse update(Long id, LoanRepaymentRequest request) {
        LoanRepayment loanRepayment = findLoanRepayment(id);
        requestMapper.map(request, loanRepayment);
        return toResponse(repository.save(loanRepayment));
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public void delete(Long id) {
        repository.delete(findLoanRepayment(id));
    }

    private LoanRepayment findLoanRepayment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LoanRepaymentNotFoundException("LoanRepayment not found: " + id));
    }

    private LoanRepaymentResponse toResponse(LoanRepayment loanRepayment) {
        return responseMapper.map(loanRepayment, LoanRepaymentResponse.class);
    }
}
