package HRMS.app.dtos.response;

import HRMS.app.data.Enum.DocumentType;
import java.time.LocalDateTime;

public record EmployeeDocumentResponse(
        Long id,
        DocumentType docType,
        String fileName,
        String storagePath,
        Long employeeId,
        LocalDateTime uploadedAt
) {}
