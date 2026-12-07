package HRMS.app.dtos.request;

import HRMS.app.data.Enum.MovementType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateMovementRecordRequest(
        @NotNull
        Long employeeId,
        @NotNull
        MovementType movementType,
        @NotNull
        LocalDate effectiveDate,
        Long fromPositionId,
        Long toPositionId
) {}
