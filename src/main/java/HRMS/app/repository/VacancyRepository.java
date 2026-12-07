package HRMS.app.repository;

import HRMS.app.data.Enum.VacancyStatus;
import HRMS.app.data.models.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {

    List<Vacancy> findAllByStatus(VacancyStatus value);
}
