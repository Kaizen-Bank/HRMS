package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import HRMS.app.data.Enum.ExitType;
import HRMS.app.data.Enum.ApprovalStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
@Table(name = "exist_requests")
public class ExistRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    @Enumerated(EnumType.STRING)
    private ExitType exitType;
    private LocalDate lastWorkingDay;
    @Enumerated(EnumType.STRING)
    private ApprovalStatus status;
}
