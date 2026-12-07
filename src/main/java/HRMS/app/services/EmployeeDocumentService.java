package HRMS.app.services;

import HRMS.app.data.Enum.DocumentType;
import HRMS.app.dtos.request.CreateEmployeeDocumentRequest;
import HRMS.app.dtos.request.UpdateEmployeeDocumentRequest;
import HRMS.app.dtos.response.EmployeeDocumentResponse;

import java.util.List;

public interface EmployeeDocumentService {

    EmployeeDocumentResponse create(CreateEmployeeDocumentRequest request);

    EmployeeDocumentResponse getById(Long id);

    List<EmployeeDocumentResponse> getAll();

    EmployeeDocumentResponse update(Long id, UpdateEmployeeDocumentRequest request);

    void delete(Long id);

    List<EmployeeDocumentResponse> getAllByDocType(DocumentType value);
}
