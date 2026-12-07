package HRMS.app.services;

import HRMS.app.dtos.request.CreatePermissionRequest;
import HRMS.app.dtos.request.UpdatePermissionRequest;
import HRMS.app.dtos.response.PermissionResponse;

import java.util.List;

public interface PermissionService {
    PermissionResponse create(CreatePermissionRequest request);
    PermissionResponse getById(Long id);
    List<PermissionResponse> getAll();
    PermissionResponse update(Long id, UpdatePermissionRequest request);
    void delete(Long id);
}
