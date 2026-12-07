package HRMS.app.services;

import HRMS.app.data.Enum.DocumentType;
import HRMS.app.data.models.EmployeeDocument;
import HRMS.app.dtos.request.CreateEmployeeDocumentRequest;
import HRMS.app.dtos.request.UpdateEmployeeDocumentRequest;
import HRMS.app.dtos.response.EmployeeDocumentResponse;
import HRMS.app.exceptions.EmploymentDocumentNotFoundException;
import HRMS.app.exceptions.FileTypeNotValidException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.EmployeeDocumentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDateTime;

@Service
@Transactional
public class EmployeeDocumentServiceImpl implements EmployeeDocumentService {

    private final EmployeeDocumentRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public EmployeeDocumentServiceImpl(
            EmployeeDocumentRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('document:manage')")
    public EmployeeDocumentResponse create(CreateEmployeeDocumentRequest request) {
        if (!request.docType().acceptsFileName(request.fileName())) {
            throw new FileTypeNotValidException("File type is not valid for document type " + request.docType());
        }
        EmployeeDocument employeeDocument = requestMapper.map(request, EmployeeDocument.class);
        employeeDocument.setDocType(request.docType());
        employeeDocument.setUploadedAt(LocalDateTime.now());
        return toResponse(repository.save(employeeDocument));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('document:manage')")
    public EmployeeDocumentResponse getById(Long id) {
        return toResponse(findEmployeeDocument(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('document:manage')")
    public List<EmployeeDocumentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('document:manage')")
    public EmployeeDocumentResponse update(Long id, UpdateEmployeeDocumentRequest request) {
        if (!request.docType().acceptsFileName(request.fileName())) {
            throw new FileTypeNotValidException("File type is not valid for document type " + request.docType());
        }
        EmployeeDocument employeeDocument = findEmployeeDocument(id);
        requestMapper.map(request, employeeDocument);
        employeeDocument.setDocType(request.docType());
        return toResponse(repository.save(employeeDocument));
    }

    @Override
    @PreAuthorize("hasAuthority('document:manage')")
    public void delete(Long id) {
        repository.delete(findEmployeeDocument(id));
    }

    private EmployeeDocument findEmployeeDocument(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmploymentDocumentNotFoundException("EmployeeDocument not found: " + id));
    }

    private EmployeeDocumentResponse toResponse(EmployeeDocument employeeDocument) {
        return responseMapper.map(employeeDocument, EmployeeDocumentResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('document:manage')")
    public List<EmployeeDocumentResponse> getAllByDocType(DocumentType value) {
        return repository.findAllByDocType(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
