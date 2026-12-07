package HRMS.app.services;

import HRMS.app.data.Enum.EmployeeBenefitStatus;
import HRMS.app.dtos.request.EmployeeBenefitRequest;
import HRMS.app.dtos.request.EmployeeBenefitRequest;
import HRMS.app.dtos.response.EmployeeBenefitResponse;

import java.util.List;

public interface EmployeeBenefitService {

    EmployeeBenefitResponse create(EmployeeBenefitRequest request);

    EmployeeBenefitResponse getById(Long id);

    List<EmployeeBenefitResponse> getAll();

    EmployeeBenefitResponse update(Long id, EmployeeBenefitRequest request);

    void delete(Long id);

    List<EmployeeBenefitResponse> getAllByStatus(EmployeeBenefitStatus value);

    EmployeeBenefitResponse changeStatus(Long id, EmployeeBenefitStatus status);
}
