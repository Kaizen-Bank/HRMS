package HRMS.app.services;

import HRMS.app.dtos.request.AuditLogRequest;
import HRMS.app.dtos.request.AuditLogRequest;
import HRMS.app.dtos.response.AuditLogResponse;

import java.util.List;

public interface AuditLogService {

    AuditLogResponse create(AuditLogRequest request);

    AuditLogResponse getById(Long id);

    List<AuditLogResponse> getAll();

    AuditLogResponse update(Long id, AuditLogRequest request);

    void delete(Long id);
}
