package HRMS.app.repository;

import HRMS.app.data.Enum.EmploymentType;
import HRMS.app.data.models.EmployeeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeRecordRepository extends JpaRepository<EmployeeRecord, Long> {

    List<EmployeeRecord> findAllByEmploymentType(EmploymentType value);
}
