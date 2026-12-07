package HRMS.app.services;

import HRMS.app.dtos.request.PayslipLineRequest;
import HRMS.app.dtos.request.PayslipLineRequest;
import HRMS.app.dtos.response.PayslipLineResponse;

import java.util.List;
import java.math.BigDecimal;

public interface PayslipLineService {
    PayslipLineResponse create(PayslipLineRequest request);
    PayslipLineResponse getById(Long id);
    List<PayslipLineResponse> getAll();
    PayslipLineResponse update(Long id, PayslipLineRequest request);
    void delete(Long id);

    BigDecimal calculateNetAmount(List<PayslipLineRequest> lines);
}
