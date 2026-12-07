package HRMS.app.dtos.request;

import java.time.LocalDate;

public record TrainingRecordRequest(
        Long employeeId,
        LocalDate completionDate,
        String certificateNo
) {
}
