package HRMS.app.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateApplicationRequest(
        @NotBlank
        String applicantName,
        @NotBlank
        @Email
        String email,
        String resumePath,
        @NotNull
        Long vacancyId
) {}
