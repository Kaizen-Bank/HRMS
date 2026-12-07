package HRMS.app.services;

import HRMS.app.data.Enum.LoanStatus;
import HRMS.app.dtos.request.CreateLoanRequest;
import HRMS.app.dtos.request.UpdateLoanRequest;
import HRMS.app.dtos.response.LoanResponse;

import java.util.List;

public interface LoanService {
    LoanResponse create(CreateLoanRequest request);
    LoanResponse getById(Long id);
    List<LoanResponse> getAll();
    LoanResponse update(Long id, UpdateLoanRequest request);
    void delete(Long id);

    LoanResponse approve(Long id);

    LoanResponse reject(Long id);

    LoanResponse activate(Long id);

    LoanResponse clear(Long id);

    List<LoanResponse> getAllByStatus(LoanStatus value);
}
