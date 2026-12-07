package HRMS.app.repository;

import HRMS.app.data.Enum.AdjustmentType;
import HRMS.app.data.models.PayrollAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PayrollAdjustmentRepository extends JpaRepository<PayrollAdjustment, Long> {

    List<PayrollAdjustment> findAllByAdjustmentType(AdjustmentType value);
}
