package HRMS.app.repository;

import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.data.models.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {

    List<ApprovalStep> findAllByDecision(ApprovalStatus value);
}
