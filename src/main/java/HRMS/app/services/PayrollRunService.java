package HRMS.app.services;

import HRMS.app.data.Enum.PayrollStatus;
import HRMS.app.dtos.request.CreatePayrollRunRequest;
import HRMS.app.dtos.request.UpdatePayrollRunRequest;
import HRMS.app.dtos.response.PayrollRunResponse;

import java.util.List;

public interface PayrollRunService {
    PayrollRunResponse create(CreatePayrollRunRequest request);
    PayrollRunResponse getById(Long id);
    List<PayrollRunResponse> getAll();
    PayrollRunResponse update(Long id, UpdatePayrollRunRequest request);
    void delete(Long id);

    PayrollRunResponse submitForApproval(Long id);

    PayrollRunResponse approve(Long id);

    PayrollRunResponse lock(Long id);

    PayrollRunResponse reverse(Long id);

    List<PayrollRunResponse> getAllByStatus(PayrollStatus value);
}
