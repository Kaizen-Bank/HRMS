package HRMS.app.services;

import HRMS.app.data.Enum.AttendanceStatus;
import HRMS.app.dtos.request.CreateAttendanceRecordRequest;
import HRMS.app.dtos.request.UpdateAttendanceRecordRequest;
import HRMS.app.dtos.response.AttendanceRecordResponse;

import java.util.List;

public interface AttendanceRecordService {

    AttendanceRecordResponse create(CreateAttendanceRecordRequest request);

    AttendanceRecordResponse getById(Long id);

    List<AttendanceRecordResponse> getAll();

    AttendanceRecordResponse update(Long id, UpdateAttendanceRecordRequest request);

    void delete(Long id);

    List<AttendanceRecordResponse> getAllByStatus(AttendanceStatus value);
}
