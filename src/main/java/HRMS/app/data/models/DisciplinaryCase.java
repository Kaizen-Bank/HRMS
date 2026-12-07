package HRMS.app.data.models;

import HRMS.app.data.Enum.ActionType;
import HRMS.app.data.Enum.DisciplinaryCaseStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "disciplinary_cases")
@Setter
@Getter
public class DisciplinaryCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "raised_by_employee_id")
    private Employee raisedBy;

    private String caseType;
    @Enumerated(EnumType.STRING)
    private DisciplinaryCaseStatus status;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    private LocalDate issuedDate;
    private LocalDate expiryDate;
}
