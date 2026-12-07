package HRMS.app.dtos.response;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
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
