package HRMS.app.services;

import HRMS.app.data.models.AuditLog;
import HRMS.app.dtos.request.AuditLogRequest;
import HRMS.app.dtos.request.AuditLogRequest;
import HRMS.app.dtos.response.AuditLogResponse;
import HRMS.app.exceptions.AuditLogNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.AuditLogRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public AuditLogServiceImpl(
            AuditLogRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public AuditLogResponse create(AuditLogRequest request) {
        AuditLog auditLog = requestMapper.map(request, AuditLog.class);
        return toResponse(repository.save(auditLog));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('audit:read')")
    public AuditLogResponse getById(Long id) {
        return toResponse(findAuditLog(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('audit:read')")
    public List<AuditLogResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public AuditLogResponse update(Long id, AuditLogRequest request) {
        AuditLog auditLog = findAuditLog(id);
        requestMapper.map(request, auditLog);
        return toResponse(repository.save(auditLog));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public void delete(Long id) {
        repository.delete(findAuditLog(id));
    }

    private AuditLog findAuditLog(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AuditLogNotFoundException("AuditLog not found: " + id));
    }

    private AuditLogResponse toResponse(AuditLog auditLog) {
        return responseMapper.map(auditLog, AuditLogResponse.class);
    }
}
