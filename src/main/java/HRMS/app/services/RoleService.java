package HRMS.app.services;

import HRMS.app.dtos.request.CreateRoleRequest;
import HRMS.app.dtos.request.UpdateRoleRequest;
import HRMS.app.dtos.request.AssignPermissionsRequest;
import HRMS.app.dtos.response.RoleResponse;

import java.util.List;

public interface RoleService {
    RoleResponse create(CreateRoleRequest request);
    RoleResponse getById(Long id);
    List<RoleResponse> getAll();
    RoleResponse update(Long id, UpdateRoleRequest request);
    void delete(Long id);

    RoleResponse assignPermissions(Long roleId, AssignPermissionsRequest request);
}
