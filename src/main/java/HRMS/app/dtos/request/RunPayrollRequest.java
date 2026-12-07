package HRMS.app.dtos.request;

import jakarta.validation.constraints.*;

public record RunPayrollRequest(
        @Min(1) @Max(12)
        int periodMonth,
        @Min(2000)
        int periodYear) {

}
