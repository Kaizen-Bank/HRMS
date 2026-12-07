package HRMS.app.repository;

import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.data.models.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Collection;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByStaffNumber(String staffNumber);

    boolean existsByEmail(String email);

    boolean existsByStaffNumberAndIdNot(String staffNumber, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<Employee> findAllByStatus(EmployeeStatus value);

    List<Employee> findAllByStatusIn(Collection<EmployeeStatus> statuses);
}
