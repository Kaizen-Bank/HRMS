package HRMS.app.repository;

import HRMS.app.data.Enum.AttendanceStatus;
import HRMS.app.data.models.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDateTime;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findAllByStatus(AttendanceStatus value);

    boolean existsByEmployeeIdAndDate(Long employeeId, LocalDateTime date);
}
