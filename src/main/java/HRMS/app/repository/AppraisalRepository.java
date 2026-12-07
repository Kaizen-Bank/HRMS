package HRMS.app.repository;

import HRMS.app.data.Enum.AppraisalStatus;
import HRMS.app.data.models.Appraisal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppraisalRepository extends JpaRepository<Appraisal, Long> {

    List<Appraisal> findAllByStatus(AppraisalStatus value);
}
