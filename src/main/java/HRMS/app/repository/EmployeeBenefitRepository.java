package HRMS.app.repository;

import HRMS.app.data.Enum.EmployeeBenefitStatus;
import HRMS.app.data.models.EmployeeBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeBenefitRepository extends JpaRepository<EmployeeBenefit, Long> {

    List<EmployeeBenefit> findAllByStatus(EmployeeBenefitStatus value);
}
