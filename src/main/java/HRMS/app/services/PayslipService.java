package HRMS.app.services;

import HRMS.app.dtos.request.PayslipRequest;
import HRMS.app.dtos.request.PayslipRequest;
import HRMS.app.dtos.response.PayslipResponse;

import java.util.List;

public interface PayslipService {
    PayslipResponse create(PayslipRequest request);
    PayslipResponse getById(Long id);
    List<PayslipResponse> getAll();
    PayslipResponse update(Long id, PayslipRequest request);
    void delete(Long id);
}
