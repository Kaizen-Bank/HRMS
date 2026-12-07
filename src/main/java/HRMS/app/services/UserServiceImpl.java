package HRMS.app.services;

import HRMS.app.data.models.Role;
import HRMS.app.data.models.User;
import HRMS.app.dtos.request.AssignRolesRequest;
import HRMS.app.dtos.request.ChangePasswordRequest;
import HRMS.app.dtos.request.CreateUserRequest;
import HRMS.app.dtos.request.UpdateUserRequest;
import HRMS.app.dtos.response.UserResponse;
import HRMS.app.exceptions.*;
import HRMS.app.repository.RoleRepository;
import HRMS.app.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper requestMapper;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.requestMapper = requestMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyInUseException("Username is already in use: " + request.username());
        }
        User user = requestMapper.map(request, User.class);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public UserResponse getById(Long id) {
        return toResponse(findUser(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = findUser(id);
        if (userRepository.existsByUsernameAndIdNot(request.username(), id)) {
            throw new DuplicateResourceException("Username is already in use: " + request.username());
        }
        requestMapper.map(request, user);
        return toResponse(userRepository.save(user));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public void delete(Long id) {
        userRepository.delete(findUser(id));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public UserResponse changePassword(Long userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        return toResponse(userRepository.save(user));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public UserResponse assignRoles(Long userId, AssignRolesRequest request) {
        User user = findUser(userId);
        if (request.roleIds() == null || request.roleIds().isEmpty()) {
            throw new InvalidRequestException("At least one role is required");
        }
        Set<Role> roles = roleRepository.findAllById(request.roleIds()).stream().collect(Collectors.toSet());
        if (roles.size() != request.roleIds().size()) {
            throw new ResourceNotFoundException("One or more role IDs were not found");
        }
        user.setRoles(roles);
        return toResponse(userRepository.save(user));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public UserResponse setEnabled(Long userId, boolean enabled) {
        User user = findUser(userId);
        user.setEnabled(enabled);
        return toResponse(userRepository.save(user));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
    }

    private UserResponse toResponse(User user) {
        List<String> roles = user.getRoles() == null
                ? List.of()
                : user.getRoles().stream().map(Role::getName).sorted().toList();
        return new UserResponse(user.getId(), user.getUsername(), user.isEnabled(), user.getLastLogin(), roles);
    }
}
