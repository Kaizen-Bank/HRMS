package HRMS.app.dtos.response;

import HRMS.app.data.Enum.TrainingRecordStatus;
import java.time.LocalDate;

public record TrainingRecordResponse(
        Long id,
        Long employeeId,
        LocalDate completionDate,
        String certificateNo,
        TrainingRecordStatus status
) {
}
