package HRMS.app.services;

import HRMS.app.data.models.Loan;
import HRMS.app.data.Enum.LoanStatus;
import HRMS.app.dtos.request.CreateLoanRequest;
import HRMS.app.dtos.request.UpdateLoanRequest;
import HRMS.app.dtos.response.LoanResponse;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.exceptions.LoanNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.LoanRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public LoanServiceImpl(
            LoanRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve') or (hasAuthority('loan:request') and @employeeAccess.isCurrentEmployee(#request.employeeId()))")
    public LoanResponse create(CreateLoanRequest request) {
        Loan loan = requestMapper.map(request, Loan.class);
        loan.setStatus(LoanStatus.REQUESTED);
        return toResponse(repository.save(loan));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('loan:read')")
    public LoanResponse getById(Long id) {
        return toResponse(findLoan(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('loan:read')")
    public List<LoanResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanResponse update(Long id, UpdateLoanRequest request) {
        Loan loan = findLoan(id);
        requestMapper.map(request, loan);
        return toResponse(repository.save(loan));
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public void delete(Long id) {
        repository.delete(findLoan(id));
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanResponse approve(Long id) {
        Loan loan = findLoan(id);
        ensureLoanTransition(loan, LoanStatus.APPROVED);
        loan.setStatus(LoanStatus.APPROVED);
        return toResponse(repository.save(loan));
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanResponse reject(Long id) {
        Loan loan = findLoan(id);
        ensureLoanTransition(loan, LoanStatus.REJECTED);
        loan.setStatus(LoanStatus.REJECTED);
        return toResponse(repository.save(loan));
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanResponse activate(Long id) {
        Loan loan = findLoan(id);
        ensureLoanTransition(loan, LoanStatus.ACTIVE);
        loan.setStatus(LoanStatus.ACTIVE);
        return toResponse(repository.save(loan));
    }

    @Override
    @PreAuthorize("hasAuthority('loan:approve')")
    public LoanResponse clear(Long id) {
        Loan loan = findLoan(id);
        ensureLoanTransition(loan, LoanStatus.CLEARED);
        loan.setStatus(LoanStatus.CLEARED);
        return toResponse(repository.save(loan));
    }

    private Loan findLoan(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + id));
    }

    private void ensureLoanTransition(Loan loan, LoanStatus next) {
        if (!loan.getStatus().canTransitionTo(next)) {
            throw new InvalidRequestException("Invalid loan status transition from " + loan.getStatus() + " to " + next);
        }
    }

    private LoanResponse toResponse(Loan loan) {
        return responseMapper.map(loan, LoanResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('loan:read')")
    public List<LoanResponse> getAllByStatus(LoanStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
