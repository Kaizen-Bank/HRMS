package HRMS.app.repository;

import HRMS.app.data.Enum.LoanStatus;
import HRMS.app.data.models.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findAllByStatus(LoanStatus value);
}
