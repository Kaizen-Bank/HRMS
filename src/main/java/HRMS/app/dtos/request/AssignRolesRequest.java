package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record AssignRolesRequest(
        @NotEmpty
        Set<Long> roleIds) {

}
