package HRMS.app.dtos.response;

import HRMS.app.data.Enum.DisciplinaryCaseStatus;
public record DisciplinaryCaseResponse(
        Long id,
        Long employeeId,
        Long raisedBy,
        String caseType,
        DisciplinaryCaseStatus status
) {}
