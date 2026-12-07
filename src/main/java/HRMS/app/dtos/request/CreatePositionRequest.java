package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePositionRequest(
        @NotBlank
        String title,
        String description,
        boolean managerial,
        @NotNull
        Long gradeId
) {}
