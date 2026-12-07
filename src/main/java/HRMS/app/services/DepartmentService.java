package HRMS.app.services;

import HRMS.app.dtos.request.CreateDepartmentRequest;
import HRMS.app.dtos.request.UpdateDepartmentRequest;
import HRMS.app.dtos.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {

    DepartmentResponse create(CreateDepartmentRequest request);

    DepartmentResponse getById(Long id);

    List<DepartmentResponse> getAll();

    DepartmentResponse update(Long id, UpdateDepartmentRequest request);

    void delete(Long id);
}
