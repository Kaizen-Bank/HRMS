package HRMS.app.services;

import HRMS.app.data.models.AttendanceRecord;
import HRMS.app.data.Enum.AttendanceStatus;
import HRMS.app.dtos.request.CreateAttendanceRecordRequest;
import HRMS.app.dtos.request.UpdateAttendanceRecordRequest;
import HRMS.app.dtos.response.AttendanceRecordResponse;
import HRMS.app.exceptions.AttendanceRecordNotFoundException;
import HRMS.app.exceptions.EmployeeNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.data.Enum.LeaveStatus;
import HRMS.app.repository.LeaveRequestRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.AttendanceRecordRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@Transactional
public class AttendanceRecordServiceImpl implements AttendanceRecordService {

    private final AttendanceRecordRepository repository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final LocalTime expectedStartTime;

    public AttendanceRecordServiceImpl(
            AttendanceRecordRepository repository,
            LeaveRequestRepository leaveRequestRepository,
            EmployeeRepository employeeRepository,
            @Value("${hrms.attendance.expected-start:09:00}") LocalTime expectedStartTime
    ) {
        this.repository = repository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeRepository = employeeRepository;
        this.expectedStartTime = expectedStartTime;
    }

    @Override
    @PreAuthorize("hasAuthority('attendance:manage')")
    public AttendanceRecordResponse create(CreateAttendanceRecordRequest request) {
        if (!employeeRepository.existsById(request.employeeId())) {
            throw new ResourceNotFoundException("Employee not found: " + request.employeeId());
        }
        boolean onLeave = isOnApprovedLeave(request.employeeId(), request.date());
        AttendanceRecord attendanceRecord = new AttendanceRecord();
        attendanceRecord.setEmployeeId(request.employeeId());
        attendanceRecord.setDate(request.date().atStartOfDay());
        attendanceRecord.setClockIn(request.clockIn());
        attendanceRecord.setClockOut(request.clockOut());
        attendanceRecord.setStatus(AttendanceStatus.fromClockIn(request.clockIn(), expectedStartTime, onLeave));
        return toResponse(repository.save(attendanceRecord));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('attendance:manage')")
    public AttendanceRecordResponse getById(Long id) {
        return toResponse(findAttendanceRecord(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('attendance:manage')")
    public List<AttendanceRecordResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('attendance:manage')")
    public AttendanceRecordResponse update(Long id, UpdateAttendanceRecordRequest request) {
        AttendanceRecord attendanceRecord = findAttendanceRecord(id);
        if (!employeeRepository.existsById(request.employeeId())) {
            throw new EmployeeNotFoundException("Employee not found: " + request.employeeId());
        }
        attendanceRecord.setEmployeeId(request.employeeId());
        attendanceRecord.setDate(request.date().atStartOfDay());
        attendanceRecord.setClockIn(request.clockIn());
        attendanceRecord.setClockOut(request.clockOut());
        boolean onLeave = isOnApprovedLeave(request.employeeId(), request.date());
        attendanceRecord.setStatus(AttendanceStatus.fromClockIn(request.clockIn(), expectedStartTime, onLeave));
        return toResponse(repository.save(attendanceRecord));
    }

    @Override
    @PreAuthorize("hasAuthority('attendance:manage')")
    public void delete(Long id) {
        repository.delete(findAttendanceRecord(id));
    }

    private AttendanceRecord findAttendanceRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AttendanceRecordNotFoundException("AttendanceRecord not found: " + id));
    }

    private AttendanceRecordResponse toResponse(AttendanceRecord attendanceRecord) {
        return new AttendanceRecordResponse(attendanceRecord.getId(), attendanceRecord.getEmployeeId(),
                attendanceRecord.getDate() == null ? null : attendanceRecord.getDate().toLocalDate(),
                attendanceRecord.getClockIn(), attendanceRecord.getClockOut(), attendanceRecord.getStatus());
    }

    private boolean isOnApprovedLeave(Long employeeId, java.time.LocalDate date) {
        return leaveRequestRepository
                .existsByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employeeId, LeaveStatus.APPROVED, date, date);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('attendance:manage')")
    public List<AttendanceRecordResponse> getAllByStatus(AttendanceStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
