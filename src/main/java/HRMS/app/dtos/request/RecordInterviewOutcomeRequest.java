package HRMS.app.dtos.request;

import jakarta.validation.constraints.*;

public record RecordInterviewOutcomeRequest(
        @NotBlank String outcome,
        @Min(0) @Max(100)
        int score) {

}
