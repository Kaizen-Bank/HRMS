package HRMS.app.dtos.request;

import HRMS.app.data.Enum.MovementType;
import java.time.LocalDate;

public record MovementRecordRequest(
        Long employeeId,
        MovementType movementType,
        LocalDate effectiveDate,
        Long fromPositionId,
        Long toPositionId
) {
}
