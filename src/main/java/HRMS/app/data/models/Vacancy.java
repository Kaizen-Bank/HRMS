package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Table;
import HRMS.app.data.Enum.VacancyStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "vacancies")
public class Vacancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private Long positionId;
    private int openings;
    private LocalDate openingDate;
    private LocalDate closeDate;
    @Enumerated(EnumType.STRING)
    private VacancyStatus status;

    @OneToMany(mappedBy = "vacancy")
    private List<Application> applications = new ArrayList<>();
}
