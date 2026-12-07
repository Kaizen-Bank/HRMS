package HRMS.app.repository;

import HRMS.app.data.models.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    java.util.Optional<Permission> findByCode(String code);
}
