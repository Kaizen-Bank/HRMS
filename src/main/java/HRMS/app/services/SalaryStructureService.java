package HRMS.app.services;

import HRMS.app.dtos.request.CreateSalaryStructureRequest;
import HRMS.app.dtos.request.UpdateSalaryStructureRequest;
import HRMS.app.dtos.response.SalaryStructureResponse;

import java.util.List;

public interface SalaryStructureService {
    SalaryStructureResponse create(CreateSalaryStructureRequest request);
    SalaryStructureResponse getById(Long id);
    List<SalaryStructureResponse> getAll();
    SalaryStructureResponse update(Long id, UpdateSalaryStructureRequest request);
    void delete(Long id);
}
