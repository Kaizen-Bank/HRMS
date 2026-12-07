package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;

public record ClockInRequest(
        @NotNull
        Long employeeId) {

}
