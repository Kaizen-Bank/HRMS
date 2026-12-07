package HRMS.app.repository;

import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.data.models.ApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {

    List<ApprovalRequest> findAllByStatus(ApprovalStatus value);
}
