package HRMS.app.services;

import HRMS.app.dtos.request.CreateAllowanceRequest;
import HRMS.app.dtos.request.UpdateAllowanceRequest;
import HRMS.app.dtos.response.AllowanceResponse;

import java.util.List;
import java.math.BigDecimal;

public interface AllowanceService {

    AllowanceResponse create(CreateAllowanceRequest request);

    AllowanceResponse getById(Long id);

    List<AllowanceResponse> getAll();

    AllowanceResponse update(Long id, UpdateAllowanceRequest request);

    void delete(Long id);

    BigDecimal calculateAmount(Long allowanceId, BigDecimal baseAmount);
}
