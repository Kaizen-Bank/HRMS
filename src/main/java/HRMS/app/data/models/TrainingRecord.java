package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import HRMS.app.data.Enum.TrainingRecordStatus;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Setter
@Getter

@Entity
@Table(name = "training_records")
public class TrainingRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private LocalDate completionDate;
    private String certificateNo;
    @Enumerated(EnumType.STRING)
    private TrainingRecordStatus status;
}
