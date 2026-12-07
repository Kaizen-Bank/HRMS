package HRMS.app.dtos.request;

import java.time.LocalDateTime;

public record AuditLogRequest(
        Long userId,
        String action,
        String moduleName,
        String entityType,
        String entityId,
        String oldValue,
        String newValue,
        LocalDateTime timestamp
) {
}
