package HRMS.app.services;

import HRMS.app.dtos.request.CreateLoanRequest;
import HRMS.app.dtos.request.UpdateLoanRequest;
import HRMS.app.dtos.response.LoanResponse;

import java.util.List;

public interface Loan {

    LoanResponse create(CreateLoanRequest request);

    LoanResponse getById(Long id);

    List<LoanResponse> getAll();

    LoanResponse update(Long id, UpdateLoanRequest request);

    void delete(Long id);
}
