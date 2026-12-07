package HRMS.app.services;

import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.dtos.request.CreateEmployeeRequest;
import HRMS.app.dtos.request.UpdateEmployeeRequest;
import HRMS.app.dtos.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {

    EmployeeResponse create(CreateEmployeeRequest request);

    EmployeeResponse getById(Long id);

    List<EmployeeResponse> getAll();

    EmployeeResponse update(Long id, UpdateEmployeeRequest request);

    EmployeeResponse changeStatus(Long id, EmployeeStatus status);

    void delete(Long id);

    List<EmployeeResponse> getAllByStatus(EmployeeStatus value);
}
