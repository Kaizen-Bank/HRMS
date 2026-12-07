package HRMS.app.services;

import HRMS.app.dtos.request.CreateAppraisalRequest;
import HRMS.app.dtos.request.UpdateAppraisalRequest;
import HRMS.app.dtos.response.AppraisalResponse;

import java.util.List;

public interface Appraisal {

    AppraisalResponse create(CreateAppraisalRequest request);

    AppraisalResponse getById(Long id);

    List<AppraisalResponse> getAll();

    AppraisalResponse update(Long id, UpdateAppraisalRequest request);

    void delete(Long id);
}
