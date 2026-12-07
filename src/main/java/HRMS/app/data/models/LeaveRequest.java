package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import HRMS.app.data.Enum.LeaveStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Setter
@Getter

@Entity
@Table(name = "leave_requests")
public class LeaveRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private int daysRequested;
    @Enumerated(EnumType.STRING)
    private LeaveStatus status;
    private Long approvalRequestId;


}
