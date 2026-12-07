package HRMS.app.dtos.request;

import HRMS.app.data.Enum.ActionType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateDisciplinaryActionRequest(
        @NotNull
        ActionType actionType,
        @NotNull
        LocalDate issuedDate,
        LocalDate expiryDate) {

}
