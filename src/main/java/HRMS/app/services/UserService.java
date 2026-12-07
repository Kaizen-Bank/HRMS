package HRMS.app.services;

import HRMS.app.dtos.request.AssignRolesRequest;
import HRMS.app.dtos.request.ChangePasswordRequest;
import HRMS.app.dtos.request.CreateUserRequest;
import HRMS.app.dtos.request.UpdateUserRequest;
import HRMS.app.dtos.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse create(CreateUserRequest request);
    UserResponse getById(Long id);
    List<UserResponse> getAll();
    UserResponse update(Long id, UpdateUserRequest request);
    void delete(Long id);
    UserResponse changePassword(Long userId, ChangePasswordRequest request);
    UserResponse assignRoles(Long userId, AssignRolesRequest request);
    UserResponse setEnabled(Long userId, boolean enabled);
}
