package HRMS.app.services;

import HRMS.app.data.Enum.AdjustmentType;
import HRMS.app.dtos.request.CreatePayrollAdjustmentRequest;
import HRMS.app.dtos.request.UpdatePayrollAdjustmentRequest;
import HRMS.app.dtos.response.PayrollAdjustmentResponse;

import java.util.List;
import java.math.BigDecimal;

public interface PayrollAdjustmentService {
    PayrollAdjustmentResponse create(CreatePayrollAdjustmentRequest request);
    PayrollAdjustmentResponse getById(Long id);
    List<PayrollAdjustmentResponse> getAll();
    PayrollAdjustmentResponse update(Long id, UpdatePayrollAdjustmentRequest request);
    void delete(Long id);

    List<PayrollAdjustmentResponse> getAllByAdjustmentType(AdjustmentType value);
    BigDecimal applyToAmount(Long adjustmentId, BigDecimal currentAmount);
}
