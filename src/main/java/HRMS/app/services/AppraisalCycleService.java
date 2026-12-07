package HRMS.app.services;

import HRMS.app.dtos.request.CreateAppraisalCycleRequest;
import HRMS.app.dtos.request.UpdateAppraisalCycleRequest;
import HRMS.app.dtos.response.AppraisalCycleResponse;

import java.util.List;

public interface AppraisalCycleService {

    AppraisalCycleResponse create(CreateAppraisalCycleRequest request);

    AppraisalCycleResponse getById(Long id);

    List<AppraisalCycleResponse> getAll();

    AppraisalCycleResponse update(Long id, UpdateAppraisalCycleRequest request);

    void delete(Long id);
}
