package HRMS.app.services;

import HRMS.app.dtos.request.CreateBenefitRequest;
import HRMS.app.dtos.request.UpdateBenefitRequest;
import HRMS.app.dtos.response.BenefitResponse;

import java.util.List;

public interface BenefitService {

    BenefitResponse create(CreateBenefitRequest request);

    BenefitResponse getById(Long id);

    List<BenefitResponse> getAll();

    BenefitResponse update(Long id, UpdateBenefitRequest request);

    void delete(Long id);
}
