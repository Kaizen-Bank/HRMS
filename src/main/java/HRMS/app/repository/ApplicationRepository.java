package HRMS.app.repository;

import HRMS.app.data.Enum.ApplicationStatus;
import HRMS.app.data.models.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findAllByStatus(ApplicationStatus value);
}
