package HRMS.app.services;

import HRMS.app.dtos.request.CreatePayrollAdjustmentRequest;
import HRMS.app.dtos.request.UpdatePayrollAdjustmentRequest;
import HRMS.app.dtos.response.PayrollAdjustmentResponse;

import java.util.List;

public interface PayrollAdjustment {

    PayrollAdjustmentResponse create(CreatePayrollAdjustmentRequest request);

    PayrollAdjustmentResponse getById(Long id);

    List<PayrollAdjustmentResponse> getAll();

    PayrollAdjustmentResponse update(Long id, UpdatePayrollAdjustmentRequest request);

    void delete(Long id);
}
