package HRMS.app.services;

import HRMS.app.dtos.request.CreatePayrollRunRequest;
import HRMS.app.dtos.request.UpdatePayrollRunRequest;
import HRMS.app.dtos.response.PayrollRunResponse;

import java.util.List;

public interface PayrollRun {

    PayrollRunResponse create(CreatePayrollRunRequest request);

    PayrollRunResponse getById(Long id);

    List<PayrollRunResponse> getAll();

    PayrollRunResponse update(Long id, UpdatePayrollRunRequest request);

    void delete(Long id);
}
