package HRMS.app.repository;

import HRMS.app.data.Enum.PayrollStatus;
import HRMS.app.data.models.PayrollRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, Long> {

    List<PayrollRun> findAllByStatus(PayrollStatus value);
}
