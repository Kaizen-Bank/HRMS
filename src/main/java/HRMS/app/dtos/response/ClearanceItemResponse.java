package HRMS.app.dtos.response;

public record ClearanceItemResponse(
        Long id,
        String department,
        boolean cleared,
        String clearedBy
) {
}
