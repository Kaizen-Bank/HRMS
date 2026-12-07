package HRMS.app.dtos.response;

import HRMS.app.data.Enum.ActionType;
import java.time.LocalDate;

public record DisciplinaryActionResponse(
        Long id,
        ActionType actionType,
        LocalDate issuedDate,
        LocalDate expiryDate
) {}
