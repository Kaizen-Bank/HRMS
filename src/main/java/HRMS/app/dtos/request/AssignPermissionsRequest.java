package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record AssignPermissionsRequest(
        @NotEmpty Set<@NotNull Long> permissionIds
) {}
