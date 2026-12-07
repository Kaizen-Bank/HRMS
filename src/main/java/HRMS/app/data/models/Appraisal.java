package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import HRMS.app.data.Enum.AppraisalStatus;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter

@Entity
@Table(name = "appraisals")
public class Appraisal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private Long appraisalId;
    private BigDecimal overallRating;
    @Enumerated(EnumType.STRING)
    private AppraisalStatus status;
}
