package HRMS.app.dtos.request;

import HRMS.app.data.Enum.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateEmployeeDocumentRequest(
        @NotNull
        DocumentType docType,
        @NotBlank
        String fileName,
        @NotBlank
        String storagePath,
        @NotNull
        Long employeeId
) {}
