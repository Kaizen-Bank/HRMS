package HRMS.app.repository;

import HRMS.app.data.Enum.ExitType;
import HRMS.app.data.models.ExistRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import HRMS.app.data.Enum.ApprovalStatus;

public interface ExistRequestRepository extends JpaRepository<ExistRequest, Long> {

    List<ExistRequest> findAllByExitType(ExitType value);

    List<ExistRequest> findAllByStatus(ApprovalStatus status);
}
