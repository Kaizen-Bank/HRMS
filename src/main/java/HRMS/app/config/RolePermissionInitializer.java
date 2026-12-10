package HRMS.app.config;

import HRMS.app.data.models.Permission;
import HRMS.app.data.models.Role;
import HRMS.app.repository.PermissionRepository;
import HRMS.app.repository.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RolePermissionInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RolePermissionInitializer(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Permission> permissions = RolePermissionCatalog.PERMISSIONS.entrySet().stream()
                .map(entry -> permissionRepository.findByCode(entry.getKey()).orElseGet(() -> {
                    Permission permission = new Permission();
                    permission.setCode(entry.getKey());
                    permission.setDescription(entry.getValue());
                    return permissionRepository.save(permission);
                }))
                .collect(Collectors.toMap(Permission::getCode, permission -> permission));

        Set<String> roles = new HashSet<>(RolePermissionCatalog.ROLE_PERMISSIONS.keySet());
        roles.add(RolePermissionCatalog.APPLICANT);
        for (String roleName : roles) {
            Role role = roleRepository.findByName(roleName).orElseGet(() -> {
                Role newRole = new Role();
                newRole.setName(roleName);
                newRole.setDescription(descriptionFor(roleName));
                return roleRepository.save(newRole);
            });

            // Apply defaults only once so deliberate permission changes are kept after startup.
            if (!RolePermissionCatalog.APPLICANT.equals(roleName) &&
                    (role.getPermissions() == null || role.getPermissions().isEmpty())) {
                Set<Permission> grants = RolePermissionCatalog.ROLE_PERMISSIONS.get(roleName).stream()
                        .map(permissions::get)
                        .collect(Collectors.toSet());
                role.setPermissions(grants);
                roleRepository.save(role);
            }
        }
    }

    private String descriptionFor(String roleName) {
        return switch (roleName) {
            case RolePermissionCatalog.APPLICANT -> "External job applicant";
            case RolePermissionCatalog.EMPLOYEE -> "Employee self-service";
            case RolePermissionCatalog.LINE_MANAGER -> "Line manager for direct reports";
            case RolePermissionCatalog.HR_OFFICER -> "Human resources administration";
            case RolePermissionCatalog.PAYROLL_OFFICER -> "Payroll administration";
            case RolePermissionCatalog.FINANCE -> "Finance approvals";
            case RolePermissionCatalog.SYSTEM_ADMIN -> "System administration";
            case RolePermissionCatalog.AUDITOR -> "Read-only audit and management access";
            default -> roleName;
        };
    }
}
