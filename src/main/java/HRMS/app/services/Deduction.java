package HRMS.app.services;

import HRMS.app.dtos.request.CreateDeductionRequest;
import HRMS.app.dtos.request.UpdateDeductionRequest;
import HRMS.app.dtos.response.DeductionResponse;

import java.util.List;

public interface Deduction {

    DeductionResponse create(CreateDeductionRequest request);

    DeductionResponse getById(Long id);

    List<DeductionResponse> getAll();

    DeductionResponse update(Long id, UpdateDeductionRequest request);

    void delete(Long id);
}
