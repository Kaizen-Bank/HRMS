package HRMS.app.repository;

import HRMS.app.data.Enum.LeaveStatus;
import HRMS.app.data.models.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findAllByStatus(LeaveStatus value);

    boolean existsByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId, LeaveStatus status, LocalDate startDate, LocalDate endDate);

    List<LeaveRequest> findAllByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LeaveStatus status, LocalDate startDate, LocalDate endDate);
}
