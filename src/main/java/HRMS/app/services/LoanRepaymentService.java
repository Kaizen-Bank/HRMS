package HRMS.app.services;

import HRMS.app.dtos.request.LoanRepaymentRequest;
import HRMS.app.dtos.request.LoanRepaymentRequest;
import HRMS.app.dtos.response.LoanRepaymentResponse;

import java.util.List;

public interface LoanRepaymentService {
    LoanRepaymentResponse create(LoanRepaymentRequest request);
    LoanRepaymentResponse getById(Long id);
    List<LoanRepaymentResponse> getAll();
    LoanRepaymentResponse update(Long id, LoanRepaymentRequest request);
    void delete(Long id);
}
