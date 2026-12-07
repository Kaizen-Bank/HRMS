package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import HRMS.app.data.Enum.ApprovalStatus;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "approval_requests")
public class ApprovalRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long workflowId;
    private String entityType;
    private Long entityId;
    private Long requestId;
    @Enumerated(EnumType.STRING)
    private ApprovalStatus status;
}
