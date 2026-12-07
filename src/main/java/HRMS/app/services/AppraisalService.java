package HRMS.app.services;

import HRMS.app.data.Enum.AppraisalStatus;
import HRMS.app.dtos.request.CreateAppraisalRequest;
import HRMS.app.dtos.request.UpdateAppraisalRequest;
import HRMS.app.dtos.response.AppraisalResponse;

import java.util.List;

public interface AppraisalService {

    AppraisalResponse create(CreateAppraisalRequest request);

    AppraisalResponse getById(Long id);

    List<AppraisalResponse> getAll();

    AppraisalResponse update(Long id, UpdateAppraisalRequest request);

    void delete(Long id);

    List<AppraisalResponse> getAllByStatus(AppraisalStatus value);

    AppraisalResponse changeStatus(Long id, AppraisalStatus status);
}
