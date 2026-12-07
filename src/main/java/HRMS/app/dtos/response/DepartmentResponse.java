package HRMS.app.dtos.response;

public record DepartmentResponse(
        Long id,
        String code,
        String name,
        Long headEmployeeId,
        Long parentId
) {}
