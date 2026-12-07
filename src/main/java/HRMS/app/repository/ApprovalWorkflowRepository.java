package HRMS.app.repository;

import HRMS.app.data.models.ApprovalWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, Long> {
}
