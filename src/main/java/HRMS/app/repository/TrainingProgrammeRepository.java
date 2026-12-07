package HRMS.app.repository;

import HRMS.app.data.models.TrainingProgramme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingProgrammeRepository extends JpaRepository<TrainingProgramme, Long> {
}
