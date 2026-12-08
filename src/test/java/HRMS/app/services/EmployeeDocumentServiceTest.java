package HRMS.app.services;

import HRMS.app.repository.EmployeeDocumentRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.data.Enum.DocumentType;
import HRMS.app.data.models.EmployeeDocument;
import HRMS.app.dtos.request.CreateEmployeeDocumentRequest;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;


@ExtendWith(MockitoExtension.class)
class EmployeeDocumentServiceTest {

    @Mock
    private EmployeeDocumentRepository repository;

    private EmployeeDocumentServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new EmployeeDocumentServiceImpl(
                repository,
                config.employeeRequestMapper(),
                config.employeeResponseMapper()
        );
    }

    @Test
    void getAllReturnsAnEmptyListWhenRepositoryHasNoRecords() {
        when(repository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.getAll().isEmpty());

        verify(repository).findAll();
    }

    @Test
    void getByIdThrowsWhenRecordDoesNotExist() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HRMS.app.exceptions.EmploymentDocumentNotFoundException.class, () -> service.getById(999L));

        verify(repository).findById(999L);
    }

    @Test
    void createPersistsDocumentTypeEnumAndEmployeeId() {
        CreateEmployeeDocumentRequest request = new CreateEmployeeDocumentRequest(
                DocumentType.CERTIFICATE, "degree.pdf", "/documents/degree.pdf", 42L);
        when(repository.save(any(EmployeeDocument.class))).thenAnswer(invocation -> {
            EmployeeDocument document = invocation.getArgument(0);
            document.setId(12L);
            return document;
        });

        var response = service.create(request);

        assertEquals(12L, response.id());
        assertEquals(DocumentType.CERTIFICATE, response.docType());
        assertEquals(42L, response.employeeId());
        assertNotNull(response.uploadedAt());
        verify(repository).save(any(EmployeeDocument.class));
    }

    @Test
    void appointmentLetterRejectsAnUnsupportedFileType() {
        var request = new CreateEmployeeDocumentRequest(DocumentType.APPOINTMENT_LETTER,
                "offer.exe", "/documents/offer.exe", 42L);
        assertThrows(HRMS.app.exceptions.FileTypeNotValidException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }
}
