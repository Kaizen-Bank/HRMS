package HRMS.app.repository;

import HRMS.app.data.Enum.DocumentType;
import HRMS.app.data.models.EmployeeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, Long> {

    List<EmployeeDocument> findAllByDocType(DocumentType value);

    List<EmployeeDocument> findAllByEmployeeIdOrderByUploadedAtDesc(Long employeeId);

    java.util.Optional<EmployeeDocument> findByIdAndEmployeeId(Long id, Long employeeId);
}
