package HRMS.app.dtos.response;

import HRMS.app.data.Enum.ApplicationStatus;

public record ApplicationResponse(
        Long id,
        String applicantName,
        String email,
        String resumePath,
        ApplicationStatus status,
        Long vacancyId
) {}
