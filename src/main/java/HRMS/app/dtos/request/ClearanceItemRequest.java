package HRMS.app.dtos.request;

public record ClearanceItemRequest(
        String department,
        boolean cleared,
        String clearedBy
) {
}
