package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;

public record EnrolRequest(
        @NotNull Long employeeId) {

}
