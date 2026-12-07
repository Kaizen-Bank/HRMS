package HRMS.app.services;

import HRMS.app.dtos.request.EmployeeBenefitRequest;
import HRMS.app.dtos.request.EmployeeBenefitRequest;
import HRMS.app.dtos.response.EmployeeBenefitResponse;

import java.util.List;

public interface EmployeeBenefit {

    EmployeeBenefitResponse create(EmployeeBenefitRequest request);

    EmployeeBenefitResponse getById(Long id);

    List<EmployeeBenefitResponse> getAll();

    EmployeeBenefitResponse update(Long id, EmployeeBenefitRequest request);

    void delete(Long id);
}
