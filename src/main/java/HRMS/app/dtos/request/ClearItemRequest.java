package HRMS.app.dtos.request;

import jakarta.validation.constraints.NotNull;

public record ClearItemRequest(
        @NotNull
        Long clearedBy) {

}
