package HRMS.app.services;

import HRMS.app.data.Enum.EmploymentType;
import HRMS.app.dtos.request.CreateEmployeeRecordRequest;
import HRMS.app.dtos.request.UpdateEmployeeRecordRequest;
import HRMS.app.dtos.response.EmployeeRecordResponse;

import java.util.List;

public interface EmployeeRecordService {

    EmployeeRecordResponse create(CreateEmployeeRecordRequest request);

    EmployeeRecordResponse getById(Long id);

    List<EmployeeRecordResponse> getAll();

    EmployeeRecordResponse update(Long id, UpdateEmployeeRecordRequest request);

    void delete(Long id);

    List<EmployeeRecordResponse> getAllByEmploymentType(EmploymentType value);
}
