package HRMS.app.dtos.request;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record ScheduleInterviewRequest(
        @NotNull
        @Future
        LocalDateTime scheduledAt,
        @NotBlank String panel) {

}
