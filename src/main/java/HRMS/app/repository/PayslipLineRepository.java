package HRMS.app.repository;

import HRMS.app.data.models.PayslipLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayslipLineRepository extends JpaRepository<PayslipLine, Long> {
}
