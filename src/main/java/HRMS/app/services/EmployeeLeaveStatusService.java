package HRMS.app.services;

import HRMS.app.data.Enum.AttendanceStatus;
import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.data.Enum.ExitType;
import HRMS.app.data.Enum.LeaveStatus;
import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.data.models.AttendanceRecord;
import HRMS.app.data.models.Employee;
import HRMS.app.data.models.ExistRequest;
import HRMS.app.data.models.LeaveRequest;
import HRMS.app.repository.AttendanceRecordRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.ExistRequestRepository;
import HRMS.app.repository.LeaveRequestRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class EmployeeLeaveStatusService {

    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExistRequestRepository existRequestRepository;

    public EmployeeLeaveStatusService(EmployeeRepository employeeRepository,
                                      LeaveRequestRepository leaveRequestRepository,
                                      AttendanceRecordRepository attendanceRecordRepository,
                                      ExistRequestRepository existRequestRepository) {
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.existRequestRepository = existRequestRepository;
    }

    public void refreshEmployeeLeaveStatus(Long employeeId, LocalDate date) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) return;

        boolean onApprovedLeave = leaveRequestRepository
                .existsByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employeeId, LeaveStatus.APPROVED, date, date);

        if (onApprovedLeave && employee.getStatus() == EmployeeStatus.ACTIVE) {
            employee.setStatus(EmployeeStatus.ON_LEAVE);
            employeeRepository.save(employee);
        } else if (!onApprovedLeave && employee.getStatus() == EmployeeStatus.ON_LEAVE) {
            employee.setStatus(EmployeeStatus.ACTIVE);
            employeeRepository.save(employee);
        }
    }

    @Scheduled(cron = "0 5 0 * * *")
    public void synchronizeDailyStatusesAndAttendance() {
        LocalDate today = LocalDate.now();
        List<Employee> employees = employeeRepository.findAllByStatusIn(
                Set.of(EmployeeStatus.ACTIVE, EmployeeStatus.ON_LEAVE));

        List<Long> employeesOnLeave = leaveRequestRepository
                .findAllByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        LeaveStatus.APPROVED, today, today)
                .stream().map(LeaveRequest::getEmployeeId).distinct().toList();

        for (Employee employee : employees) {
            boolean onLeave = employeesOnLeave.contains(employee.getId());
            if (onLeave && employee.getStatus() == EmployeeStatus.ACTIVE) {
                employee.setStatus(EmployeeStatus.ON_LEAVE);
                employeeRepository.save(employee);
            } else if (!onLeave && employee.getStatus() == EmployeeStatus.ON_LEAVE) {
                employee.setStatus(EmployeeStatus.ACTIVE);
                employeeRepository.save(employee);
            }

            if (!attendanceRecordRepository.existsByEmployeeIdAndDate(employee.getId(), today.atStartOfDay())) {
                AttendanceRecord attendance = new AttendanceRecord();
                attendance.setEmployeeId(employee.getId());
                attendance.setDate(today.atStartOfDay());
                attendance.setStatus(onLeave ? AttendanceStatus.ON_LEAVE : AttendanceStatus.ABSENT);
                attendanceRecordRepository.save(attendance);
            }
        }

        for (ExistRequest exit : existRequestRepository.findAllByStatus(ApprovalStatus.APPROVED)) {
            if (exit.getExitType().isEffectiveOn(exit.getLastWorkingDay(), today)) {
                Employee employee = employeeRepository.findById(exit.getEmployeeId()).orElse(null);
                if (employee != null && employee.getStatus() != EmployeeStatus.EXITED &&
                        employee.getStatus().canTransitionTo(EmployeeStatus.EXITED)) {
                    employee.setStatus(EmployeeStatus.EXITED);
                    employeeRepository.save(employee);
                }
            }
        }
    }
}
