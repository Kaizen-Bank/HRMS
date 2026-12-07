package HRMS.app.services;

import HRMS.app.dtos.request.CreateEmployeeDocumentRequest;
import HRMS.app.dtos.request.UpdateEmployeeDocumentRequest;
import HRMS.app.dtos.response.EmployeeDocumentResponse;

import java.util.List;

public interface EmployeeDocument {

    EmployeeDocumentResponse create(CreateEmployeeDocumentRequest request);

    EmployeeDocumentResponse getById(Long id);

    List<EmployeeDocumentResponse> getAll();

    EmployeeDocumentResponse update(Long id, UpdateEmployeeDocumentRequest request);

    void delete(Long id);
}
