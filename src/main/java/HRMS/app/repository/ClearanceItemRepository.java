package HRMS.app.repository;

import HRMS.app.data.models.ClearanceItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClearanceItemRepository extends JpaRepository<ClearanceItem, Long> {
}
