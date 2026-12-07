package HRMS.app.dtos.response;

import HRMS.app.data.Enum.MovementType;
import java.time.LocalDate;

public record MovementRecordResponse(
        Long id,
        Long employeeId,
        MovementType movementType,
        LocalDate effectiveDate,
        Long fromPositionId,
        Long toPositionId
) {
}
